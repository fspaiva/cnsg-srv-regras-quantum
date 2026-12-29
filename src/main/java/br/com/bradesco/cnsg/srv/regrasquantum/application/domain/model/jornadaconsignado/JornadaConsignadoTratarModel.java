package br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.jornadaconsignado;

import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class JornadaConsignadoTratarModel {
	private ObjectId id;
	private Object sContdRquisJornd;
	private Object sContdResptJornd;
	private String cRetorJornd;
	private String rRetorJornd;
	private String cProtJornd;
	private RetentativaTratarModel sTentvJornd;
	private Integer nPriorJornd;
	private String iProdtTrans;
	private String iJorndTrans;
	private List<HistoricoStatusTratarModel> aHistEstJornd;
	private Object sContdTransPrincRespt;

	public JornadaConsignadoTratarModel() {
	}

	public static Builder builder() {
		return new Builder();
	}

	public static class Builder {
		private final JornadaConsignadoTratarModel model = new JornadaConsignadoTratarModel();

		public Builder id(ObjectId id) {
			model.id = id;
			return this;
		}

		public Builder sContdRquisJornd(Object sContdRquisJornd) {
			model.sContdRquisJornd = sContdRquisJornd;
			return this;
		}

		public Builder sContdResptJornd(Object sContdResptJornd) {
			model.sContdResptJornd = sContdResptJornd;
			return this;
		}

		public Builder cRetorJornd(String cRetorJornd) {
			model.cRetorJornd = cRetorJornd;
			return this;
		}

		public Builder rRetorJornd(String rRetorJornd) {
			model.rRetorJornd = rRetorJornd;
			return this;
		}

		public Builder cProtJornd(String cProtJornd) {
			model.cProtJornd = cProtJornd;
			return this;
		}

		public Builder sTentvJornd(RetentativaTratarModel sTentvJornd) {
			model.sTentvJornd = sTentvJornd;
			return this;
		}

		public Builder nPriorJornd(Integer nPriorJornd) {
			model.nPriorJornd = nPriorJornd;
			return this;
		}

		public Builder iProdtTrans(String iProdtTrans) {
			model.iProdtTrans = iProdtTrans;
			return this;
		}

		public Builder iJorndTrans(String iJorndTrans) {
			model.iJorndTrans = iJorndTrans;
			return this;
		}

		public Builder aHistEstJornd(List<HistoricoStatusTratarModel> aHistEstJornd) {
			model.aHistEstJornd = aHistEstJornd;
			return this;
		}

		public Builder sContdTransPrincRespt(Object sContdTransPrincRespt) {
			model.sContdTransPrincRespt = sContdTransPrincRespt;
			return this;
		}

		public JornadaConsignadoTratarModel build() {
			return model;
		}
	}

	public ObjectId getId() {
		return id;
	}

	public void setId(ObjectId id) {
		this.id = id;
	}

	public Object getsContdRquisJornd() {
		return sContdRquisJornd;
	}

	public void setsContdRquisJornd(Object sContdRquisJornd) {
		this.sContdRquisJornd = sContdRquisJornd;
	}

	public Object getsContdResptJornd() {
		return sContdResptJornd;
	}

	public void setsContdResptJornd(Object sContdResptJornd) {
		this.sContdResptJornd = sContdResptJornd;
	}

	public String getcRetorJornd() {
		return cRetorJornd;
	}

	public void setcRetorJornd(String cRetorJornd) {
		this.cRetorJornd = cRetorJornd;
	}

	public String getrRetorJornd() {
		return rRetorJornd;
	}

	public void setrRetorJornd(String rRetorJornd) {
		this.rRetorJornd = rRetorJornd;
	}

	public String getcProtJornd() {
		return cProtJornd;
	}

	public void setcProtJornd(String cProtJornd) {
		this.cProtJornd = cProtJornd;
	}

	public RetentativaTratarModel getsTentvJornd() {
		return sTentvJornd;
	}

	public void setsTentvJornd(RetentativaTratarModel sTentvJornd) {
		this.sTentvJornd = sTentvJornd;
	}

	public Integer getnPriorJornd() {
		return nPriorJornd;
	}

	public void setnPriorJornd(Integer nPriorJornd) {
		this.nPriorJornd = nPriorJornd;
	}

	public String getiProdtTrans() {
		return iProdtTrans;
	}

	public void setiProdtTrans(String iProdtTrans) {
		this.iProdtTrans = iProdtTrans;
	}

	public String getiJorndTrans() {
		return iJorndTrans;
	}

	public void setiJorndTrans(String iJorndTrans) {
		this.iJorndTrans = iJorndTrans;
	}

	public List<HistoricoStatusTratarModel> getaHistEstJornd() {
		return aHistEstJornd;
	}

	public void setaHistEstJornd(List<HistoricoStatusTratarModel> aHistEstJornd) {
		this.aHistEstJornd = aHistEstJornd;
	}

	public Object getsContdTransPrincRespt() {
		return sContdTransPrincRespt;
	}

	public void setsContdTransPrincRespt(Object sContdTransPrincRespt) {
		this.sContdTransPrincRespt = sContdTransPrincRespt;
	}

	public void addHistoricoStatus(HistoricoStatusTratarModel historicoStatus) {
		if (this.aHistEstJornd == null) {
			this.aHistEstJornd = new ArrayList<>();
		}
		this.aHistEstJornd.add(historicoStatus);
	}

	@Override
	public int hashCode() {
		return Objects.hash(aHistEstJornd, cProtJornd, cRetorJornd, iJorndTrans, iProdtTrans, id, nPriorJornd,
				rRetorJornd, sContdResptJornd, sContdRquisJornd, sTentvJornd);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		JornadaConsignadoTratarModel other = (JornadaConsignadoTratarModel) obj;
		return Objects.equals(aHistEstJornd, other.aHistEstJornd) && Objects.equals(cProtJornd, other.cProtJornd)
				&& Objects.equals(cRetorJornd, other.cRetorJornd) && Objects.equals(iJorndTrans, other.iJorndTrans)
				&& Objects.equals(iProdtTrans, other.iProdtTrans) && Objects.equals(id, other.id)
				&& Objects.equals(nPriorJornd, other.nPriorJornd) && Objects.equals(rRetorJornd, other.rRetorJornd)
				&& Objects.equals(sContdResptJornd, other.sContdResptJornd)
				&& Objects.equals(sContdRquisJornd, other.sContdRquisJornd)
				&& Objects.equals(sTentvJornd, other.sTentvJornd);
	}

	@Override
	public String toString() {
		return "JornadaConsignadoTratarModel [id=" + id + ", sContdRquisJornd=" + sContdRquisJornd
				+ ", sContdResptJornd=" + sContdResptJornd + ", cRetorJornd=" + cRetorJornd + ", rRetorJornd="
				+ rRetorJornd + ", cProtJornd=" + cProtJornd + ", sTentvJornd=" + sTentvJornd + ", nPriorJornd="
				+ nPriorJornd + ", iProdtTrans=" + iProdtTrans + ", iJorndTrans=" + iJorndTrans + ", aHistEstJornd="
				+ aHistEstJornd + "]";
	}

}
