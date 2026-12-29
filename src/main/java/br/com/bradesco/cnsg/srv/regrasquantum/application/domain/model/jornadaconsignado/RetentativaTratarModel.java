package br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.jornadaconsignado;

import java.time.LocalDateTime;
import java.util.Objects;

public class RetentativaTratarModel {

    private Integer qTentvRstteJornd;
	private LocalDateTime dProxTentvJornd;

	public RetentativaTratarModel(Integer qTentvRstteJornd, LocalDateTime dProxTentvJornd) {
		super();
		this.qTentvRstteJornd = qTentvRstteJornd;
		this.dProxTentvJornd = dProxTentvJornd;
	}

	public RetentativaTratarModel() {
		super();
	}

	public Integer getqTentvRstteJornd() {
		return qTentvRstteJornd;
	}

	public void setqTentvRstteJornd(Integer qTentvRstteJornd) {
		this.qTentvRstteJornd = qTentvRstteJornd;
	}

	public LocalDateTime getdProxTentvJornd() {
		return dProxTentvJornd;
	}

	public void setdProxTentvJornd(LocalDateTime dProxTentvJornd) {
		this.dProxTentvJornd = dProxTentvJornd;
	}

	@Override
	public int hashCode() {
		return Objects.hash(dProxTentvJornd, qTentvRstteJornd);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		RetentativaTratarModel other = (RetentativaTratarModel) obj;
		return Objects.equals(dProxTentvJornd, other.dProxTentvJornd)
				&& Objects.equals(qTentvRstteJornd, other.qTentvRstteJornd);
	}

	@Override
	public String toString() {
		return "RetentativaTratarModel [qTentvRstteJornd=" + qTentvRstteJornd + ", dProxTentvJornd=" + dProxTentvJornd
				+ "]";
	}

}
