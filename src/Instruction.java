record Instruction(Operation operation, long operand) {
    Instruction {
        if (operand < 0 || operand > operation.maximum()) {
            throw new IllegalArgumentException(operation + " допускает поле B от 0 до " + operation.maximum());
        }
    }

    String fields() {
        String value = "A=" + operation.code;
        return "(" + value + (operation.hasOperand() ? ", B=" + operand : "") + ")";
    }
}
