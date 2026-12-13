package bean.eredua;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import businessLogic.BLFacade;
import domain.Sale;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("querySalesByStatus")
@ViewScoped
public class QuerySalesByStatusBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private int status;
	private List<Sale> sales;
	private Sale selected;

	private List<SaleStatus> statusList;

	@Inject
	private UserSessionBean userSession;

	public QuerySalesByStatusBean() {
		statusList = new ArrayList<>();
		statusList.add(new SaleStatus(0, "Berria"));
		statusList.add(new SaleStatus(1, "Oso ona"));
		statusList.add(new SaleStatus(2, "Egokia"));
		statusList.add(new SaleStatus(3, "Oso zaharra"));
	}

	public void searchByStatus() {
		selected = null;
		try {
			BLFacade bl = FacadeBean.getBusinessLogic();
			sales = bl.getSalesByStatus(status);
		} catch (Exception e) {
			sales = new ArrayList<>();
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea bilatzean: " + e.getMessage(), null));
		}
	}

	public void buy() {
		FacesContext ctx = FacesContext.getCurrentInstance();
		if (!userSession.isLoggedIn()) {
			ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Saioa hasi behar duzu erosteko", null));
			return;
		}
		try {
			FacadeBean.getBusinessLogic().buySale(userSession.getEmail(), selected.getSaleNumber());
			searchByStatus();
			ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Erosketa ondo egin da", null));
		} catch (Exception e) {
			String msg = (e.getMessage() != null) ? e.getMessage() : e.getClass().getSimpleName();
			searchByStatus();
			ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, msg, null));
		}
	}

	public String statusText(int code) {
		for (SaleStatus s : statusList) {
			if (s.getCode() == code) {
				return s.getStatus();
			}
		}
		return String.valueOf(code);
	}

	public List<Sale> getSales() {
		if (sales == null) {
			sales = new ArrayList<>();
		}
		return sales;
	}

	public void setSales(List<Sale> sales) {
		this.sales = sales;
	}

	public Sale getSelected() {
		return selected;
	}

	public void setSelected(Sale selected) {
		this.selected = selected;
	}

	public int getStatus() {
		return status;
	}

	public void setStatus(int status) {
		this.status = status;
	}

	public List<SaleStatus> getStatusList() {
		return statusList;
	}

	public void setStatusList(List<SaleStatus> statusList) {
		this.statusList = statusList;
	}
}