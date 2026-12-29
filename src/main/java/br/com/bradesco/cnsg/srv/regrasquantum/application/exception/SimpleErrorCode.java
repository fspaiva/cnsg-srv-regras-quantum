package br.com.bradesco.cnsg.srv.regrasquantum.application.exception;

public enum SimpleErrorCode implements ErrorCode {

    INVALIDPARAMETER("O parâmetro '%s' fornecido é inválido ou nulo."),

    INVALIDPARAMETERS("Os parâmetros '%s' fornecidos são inválidos ou nulos."),

    NOTFOUND("O %s solicitado com o ID %s não foi encontrado.");

    private final String message;
	private final String code;

    SimpleErrorCode(String message) {
        this.message = message;
		this.code = name();
	}

	@Override
	public String getCode() {
		return code;
	}

	@Override
	public String getMessage() {
		return message;
	}


	public String getMessage(Object... args) {
        return message.formatted(args);
    }

}
