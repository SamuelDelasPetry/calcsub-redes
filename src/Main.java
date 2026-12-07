public class Main {
    public static void main(String[] args) {
        if (!entradaValida(args)) {
            return;
        }

        String ip = args[0];
        String mask = args[1];
        String decMask;
        String prefix;

        if (mask.startsWith("/")) {
            prefix = mask;
            decMask = maskToDec(mask);
        } else {
            decMask = mask;
            prefix = maskToPrefix(mask);
        }

        String ipBinary = decToBinary(ip);
        String maskBinary = decToBinary(decMask);

        // Calcula a rede e o broadcast em binário e depois converte para decimal
        String networkBinary = calcNetworkBinary(ipBinary, maskBinary);
        String broadcastBinary = calcBroadcastBinary(networkBinary, maskBinary);

        String networkAdd = changeToDec(networkBinary);
        String broadcastAdd = changeToDec(broadcastBinary);

        // Calcula a quantidade de hosts e a faixa de endereços utilizáveis
        int prefixLength = Integer.parseInt(prefix.substring(1));
        long hosts = calcHosts(prefixLength);
        String firstHost = calcFirstHost(ip, networkAdd, prefixLength);
        String lastHost = calcLastHost(ip, broadcastAdd, prefixLength);

        // Exibe o resultado. Em /31 e /32 não há endereço de rede nem de broadcast
        System.out.println("Endereço IP (binário)    :  " + ipBinary);
        System.out.println("Máscara (prefixo)        :  " + prefix);
        System.out.println("Máscara (decimal)        :  " + decMask);
        System.out.println("Máscara (binário)        :  " + maskBinary);
        if (prefixLength >= 31) {
            System.out.println("Endereço da rede         :  não há");
            System.out.println("Endereço de broadcast    :  não há");
        } else {
            System.out.println("Endereço da rede         :  " + networkAdd);
            System.out.println("Endereço de broadcast    :  " + broadcastAdd);
        }
        System.out.println("Quantidade de hosts      :  " + hosts);
        System.out.println("Faixa de hosts           :  " + firstHost + " a " + lastHost);

    }

    // Confere os args
    public static boolean entradaValida(String[] args) {
        if (args.length != 2) {
            System.out.println("Uso: java Main <ip> <mascara>");
            return false;
        }

        if (!octetosValidos(args[0])) {
            System.out.println("Endereço IP inválido");
            return false;
        }

        if (!maskValida(args[1])) {
            System.out.println("Máscara inválida");
            return false;
        }

        return true;
    }

    // Converte decimal para binário.
    public static String decToBinary(String s) {
        StringBuilder result = new StringBuilder();

        for (String octeto : s.split("\\.")) {
            result.append(changeToBinary(octeto) + ".");
        }

        // Remove o ponto que sobra no final
        result.deleteCharAt(result.length() - 1);

        return result.toString();
    }

    // Calcula endereço da rede em binário com um AND entre ip e máscara
    public static String calcNetworkBinary(String ipBinary, String maskBinary) {
        String networkBinary = "";

        for (int j = 0; j < ipBinary.length(); j++) {
            char c1 = ipBinary.charAt(j);
            char c2 = maskBinary.charAt(j);

            if (c1 == '.') {
                networkBinary += ".";
            } else if (isIt(c1) && isIt(c2)) {
                networkBinary += "1";
            } else {
                networkBinary += "0";
            }
        }

        return networkBinary;
    }

    // Calcula broadcast em binário, mantém os bits da rede onde a máscara é 1
    // e coloca 1 em todos os bits do host (onde a máscara é 0)
    public static String calcBroadcastBinary(String networkBinary, String maskBinary) {
        String broadcastBinary = "";

        for (int j = 0; j < networkBinary.length(); j++) {
            char c1 = networkBinary.charAt(j);
            char c2 = maskBinary.charAt(j);

            if (c1 == '.') {
                broadcastBinary += ".";
            } else if (c2 == '1') {
                broadcastBinary += c1;
            } else {
                broadcastBinary += "1";
            }
        }

        return broadcastBinary;
    }

    // Calcula a quantidade de hosts: 2^(32 - prefixo) - 2 (rede e broadcast)
    // Exceções /31 e /32
    public static long calcHosts(int prefixLength) {
        long hosts;

        if (prefixLength == 31) {
            hosts = 2;
        } else if (prefixLength == 32) {
            hosts = 1;
        } else {
            hosts = 1;

            for (int i = 0; i < 32 - prefixLength; i++) {
                hosts *= 2;
            }

            hosts -= 2;
        }

        return hosts;
    }

    // endereço da rede + 1
    // /31 é o endereço da rede e /32 é o ip
    public static String calcFirstHost(String ip, String networkAdd, int prefixLength) {
        if (prefixLength == 31) {
            return networkAdd;

        } else if (prefixLength == 32) {
            return ip;

        } else {
            String[] first = networkAdd.split("\\.");

            // Soma 1 a partir do último octeto
            for (int i = 3; i >= 0; i--) {
                int value = Integer.parseInt(first[i]);

                if (value < 255) {
                    first[i] = String.valueOf(value + 1);
                    break;
                }

                first[i] = "0";
            }

            return String.join(".", first);
        }
    }

    // endereço de broadcast - 1
    // /31 é o endereço de broadcast e /32 é o ip
    public static String calcLastHost(String ip, String broadcastAdd, int prefixLength) {
        if (prefixLength == 31) {
            return broadcastAdd;

        } else if (prefixLength == 32) {
            return ip;

        } else {
            String[] last = broadcastAdd.split("\\.");

            // Subtrai 1 a partir do último octeto
            for (int i = 3; i >= 0; i--) {
                int value = Integer.parseInt(last[i]);

                if (value > 0) {
                    last[i] = String.valueOf(value - 1);
                    break;
                }

                last[i] = "255";
            }

            return String.join(".", last);
        }
    }

    public static boolean soDigitos(String s) {
        if (s.length() == 0) {
            return false;
        }

        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);

            if (c < '0' || c > '9') {
                return false;
            }
        }

        return true;
    }

    // Confere se tem formato de 4 octetos de 0 a 255
    public static boolean octetosValidos(String s) {
        // O -1 mantém os campos vazios do final, "1.2.3.4." gera 5 partes e é recusado
        String[] octetos = s.split("\\.", -1);

        if (octetos.length != 4) {
            return false;
        }

        for (String octeto : octetos) {
            if (!soDigitos(octeto) || octeto.length() > 3) {
                return false;
            }

            if (Integer.parseInt(octeto) > 255) {
                return false;
            }
        }

        return true;
    }

    // Confere a máscara nos dois formatos
    public static boolean maskValida(String mask) {
        if (mask.startsWith("/")) {
            String numero = mask.substring(1);

            if (!soDigitos(numero) || numero.length() > 2) {
                return false;
            }

            if (numero.length() > 1 && numero.charAt(0) == '0') {
                return false;
            }

            int prefixo = Integer.parseInt(numero);
            return prefixo >= 0 && prefixo <= 32;
        }

        // Decimal
        if (!octetosValidos(mask)) {
            return false;
        }

        String bits = "";

        for (String octeto : mask.split("\\.")) {
            bits += changeToBinary(octeto);
        }

        // Os bits 1 precisam vir todos antes dos 0's.

        boolean achouZero = false;

        for (int i = 0; i < bits.length(); i++) {
            char c = bits.charAt(i);

            if (c == '0') {
                achouZero = true;
            } else if (achouZero) {
                return false;
            }
        }

        return true;
    }

    public static boolean isIt(char c) {
        if (c == '1')
            return true;
        return false;
    }

    public static String maskToDec(String s) {
        switch (s) {
            case "/0":
                return "0.0.0.0";
            case "/1":
                return "128.0.0.0";
            case "/2":
                return "192.0.0.0";
            case "/3":
                return "224.0.0.0";
            case "/4":
                return "240.0.0.0";
            case "/5":
                return "248.0.0.0";
            case "/6":
                return "252.0.0.0";
            case "/7":
                return "254.0.0.0";
            case "/8":
                return "255.0.0.0";
            case "/9":
                return "255.128.0.0";
            case "/10":
                return "255.192.0.0";
            case "/11":
                return "255.224.0.0";
            case "/12":
                return "255.240.0.0";
            case "/13":
                return "255.248.0.0";
            case "/14":
                return "255.252.0.0";
            case "/15":
                return "255.254.0.0";
            case "/16":
                return "255.255.0.0";
            case "/17":
                return "255.255.128.0";
            case "/18":
                return "255.255.192.0";
            case "/19":
                return "255.255.224.0";
            case "/20":
                return "255.255.240.0";
            case "/21":
                return "255.255.248.0";
            case "/22":
                return "255.255.252.0";
            case "/23":
                return "255.255.254.0";
            case "/24":
                return "255.255.255.0";
            case "/25":
                return "255.255.255.128";
            case "/26":
                return "255.255.255.192";
            case "/27":
                return "255.255.255.224";
            case "/28":
                return "255.255.255.240";
            case "/29":
                return "255.255.255.248";
            case "/30":
                return "255.255.255.252";
            case "/31":
                return "255.255.255.254";
            case "/32":
                return "255.255.255.255";
            default:
                return "Máscara inválida";
        }
    }

    // Converte a máscara decimal para prefixo
    public static String maskToPrefix(String s) {
        int prefix = 0;

        String[] octets = s.split("\\.");

        for (String octeto : octets) {
            String binary = changeToBinary(octeto);

            for (int i = 0; i < binary.length(); i++) {
                if (binary.charAt(i) == '1') {
                    prefix++;
                }
            }
        }

        return "/" + prefix;
    }

    // Converte um octeto para binário com 8 dígitos
    public static String changeToBinary(String s) {
        int num = Integer.parseInt(s);
        return completeZeros(Integer.toBinaryString(num));
    }

    // Converte um binário para decimal
    public static String changeToDec(String s) {
        String resultado = "";
        String[] octets = s.split("\\.");

        for (String octeto : octets) {
            resultado += Integer.parseInt(octeto, 2) + ".";
        }

        return resultado.substring(0, resultado.length() - 1);
    }

    public static String completeZeros(String s) {
        String zeros = "";
        if (s.length() < 8) {
            for (int i = 0; i < 8 - s.length(); i++) {
                zeros += "0";
            }
            s = zeros + s;
        } else
            return s;
        return s;
    }

}