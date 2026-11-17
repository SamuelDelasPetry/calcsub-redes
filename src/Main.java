public class Main {
    public static void main(String[] args) {
        String ip = args[0];
        String mask = args[1];
        String networkAdd = "";
        String decMask;
        String ipBinary, maskBinary, networkBinary = "";

        StringBuilder ipResult = new StringBuilder(), maskResult = new StringBuilder();

        decMask = maskToDec(mask);

        String[] ipOctets = ip.split("\\.");
        String[] decMaskOctets = decMask.split("\\.");

        for (String octeto : ipOctets) {
            ipBinary = changeToBinary(octeto);
            ipResult.append(ipBinary + ".");
        }

        for (String octeto : decMaskOctets) {
            maskBinary = changeToBinary(octeto);
            maskResult.append(maskBinary + ".");
        }

        ipResult.deleteCharAt(ipResult.length() - 1);
        maskResult.deleteCharAt(maskResult.length() - 1);

        String temp1 = ipResult.toString();
        String temp2 = maskResult.toString();

        for (int j = 0; j < temp1.length(); j++) {
            char c1 = temp1.charAt(j);
            char c2 = temp2.charAt(j);

            if (c1 == '.') {
                networkBinary += ".";
            } else if (isIt(c1) && isIt(c2)) {
                networkBinary += "1";
            } else {
                networkBinary += "0";
            }
        }

        networkAdd = changeToDec(networkBinary, networkAdd);

        System.out.println("Endereço IP (binário) :  " + ipResult.toString());
        System.out.println("Máscara (prefixo)     :  " + mask);
        System.out.println("Máscara (decimal)     :  " + decMask);
        System.out.println("Máscara (binário)     :  " + maskResult.toString());
        System.out.println("Endereço da rede      :  " + networkAdd);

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

    public static String changeToBinary(String s) {
        int num = Integer.parseInt(s);
        return completeZeros(Integer.toBinaryString(num));
    }

    public static String changeToDec(String s, String networkAdd) {
        String[] octets = s.split("\\.");
        for (String octeto : octets) {
            networkAdd += Integer.parseInt(octeto, 2) + ".";
        }

        return networkAdd.substring(0, networkAdd.length() - 1);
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