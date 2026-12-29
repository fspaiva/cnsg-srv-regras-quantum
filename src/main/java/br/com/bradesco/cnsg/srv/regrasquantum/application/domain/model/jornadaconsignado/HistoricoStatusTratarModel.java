package br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.jornadaconsignado;

import java.time.LocalDateTime;
import java.util.Objects;

public class HistoricoStatusTratarModel {
	private String rEstJornd;
	private String rErroJornd;
    private LocalDateTime dEstJornd;

	public HistoricoStatusTratarModel() {
		super();
	}

	public HistoricoStatusTratarModel(LocalDateTime dEstJornd, String rEstJornd, String rErroJornd) {
		super();
		this.dEstJornd = dEstJornd;
		this.rEstJornd = rEstJornd;
		this.rErroJornd = rErroJornd;
	}

	public LocalDateTime getdEstJornd() {
		return dEstJornd;
	}

	public void setdEstJornd(LocalDateTime dEstJornd) {
		this.dEstJornd = dEstJornd;
	}

	public String getrEstJornd() {
		return rEstJornd;
	}

	public void setrEstJornd(String rEstJornd) {
		this.rEstJornd = rEstJornd;
	}

	public String getrErroJornd() {
		return rErroJornd;
	}

	public void setrErroJornd(String rErroJornd) {
		this.rErroJornd = rErroJornd;
	}

	@Override
	public int hashCode() {
		return Objects.hash(dEstJornd, rErroJornd, rEstJornd);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		HistoricoStatusTratarModel other = (HistoricoStatusTratarModel) obj;
		return Objects.equals(dEstJornd, other.dEstJornd) && Objects.equals(rErroJornd, other.rErroJornd)
				&& Objects.equals(rEstJornd, other.rEstJornd);
	}

	@Override
	public String toString() {
		return "HistoricoStatusTratarModel [dEstJornd=" + dEstJornd + ", rEstJornd=" + rEstJornd + ", rErroJornd="
				+ rErroJornd + "]";
	}

}
