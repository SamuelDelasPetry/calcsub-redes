public class Main {
    public static void main(String[] args) {
        StringBuilder result = new StringBuilder();
        String binary;

        String[] octetos = "192.168.1.58".split("\\.");
       
        for (String octeto : octetos) {
            binary = changeToBinary(octeto);
            result.append(binary + ".");
        }

        result.deleteCharAt(result.length()-1);

        System.out.println(result.toString());
    }

    public static String changeToBinary(String s) {
        int num = Integer.parseInt(s);
        return completeZeros(Integer.toBinaryString(num));
    }

    public static String completeZeros(String s) {
        String zeros = "";
        if (s.length() < 8) {
            for(int i = 0; i < 8 - s.length(); i++){
                zeros += "0";
            }
            s = zeros + s;
        } else return s;
        return s;
    }

}