public class Calculator {
    private final String expression;
    private int position;

    public Calculator (String expression){
        this.expression = expression;
        this.position = 0;
    }

    private static int evaluate(String expression){
        if (expression == null) {
            throw new IllegalArgumentException(
                    "Вырадение не может быть пустым"
            );
        }
        Calculator calculator = new Calculator(expression);

        int result = calculator.ParseExpression();

        calculator.skipSpaces();

        if (calculator.position != expression.length()) {
            throw new IllegalArgumentException(
                    "Недопустимый символ на позиции " + calculator.position
            );
        }

        return result;
    }

    private int ParseExpression(){
        int result = ParseImp();

        while (true){
            skipSpaces();

            if(match('+')){
                result += ParseImp();
            }
            else if(match('-')){
                result -= ParseImp();
            }
            else {
                return result;
            }
        }
    }

    private int ParseImp(){
        int result = ParseBrackets();

        while (true){
            if(match('*')){
                result *= ParseBrackets();
            }
            else if(match('/')){
                int divisor = ParseBrackets();

                if (divisor == 0){
                    throw new IllegalArgumentException(
                            "Деление на ноль запрещено"
                    );
                }

                result /= divisor;
            }
            else {
                return result;
            }
        }
    }

    private int ParseBrackets(){
        skipSpaces();

        if (match('+')){
            return ParseImp();
        }
        else if (match('-')){
            return -ParseImp();
        }
        else if (match('(')){
            int result = ParseExpression();

            skipSpaces();

            if (!match(')')) {
                throw new IllegalArgumentException(
                        "Отсутствует закрывающая скобка"
                );
            }

            return result;
        }

        return ParseNumber();
    }

    private int ParseNumber(){
        skipSpaces();

        int start = position;

        while (position < expression.length() && Character.isDigit(expression.charAt(position))){
            position++;
        }

        if(start == position){
            throw new IllegalArgumentException(
                    "Ожидалось чилсо на позиции " + position
            );
        }

        try {
            return Integer.parseInt(expression.substring(start, position)
            );
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Число не целое"
            );
        }
    }

    private void skipSpaces() {
        while (position < expression.length() && Character.isWhitespace(expression.charAt(position))) {
            position++;
        }
    }

    private boolean match(char expected){
        if (position < expression.length() && expression.charAt(position) == expected){
            position++;
            return true;
        }
        return false;
    }

    public static void main(String[] args) {
        System.out.println(evaluate("2+3*4"));       // 14
        System.out.println(evaluate("(2+3)*4"));     // 20
        System.out.println(evaluate("10/2-3"));      // 2
        System.out.println(evaluate("2*(3+4)-5"));   // 9
        System.out.println(evaluate(" 2 + 2 "));     // 4
        System.out.println(evaluate("-5+10"));       // 5
    }
}
