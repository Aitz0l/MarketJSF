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

@Named("querySales")
@ViewScoped
public class QuerySalesBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private String text = "";
	private List<Sale> sales;
	private Sale selected;

	@Inject
	private CreateSaleBean createSaleBean;

	public void search() {
		selected = null;
		try {
			BLFacade bl = FacadeBean.getBusinessLogic();
			sales = bl.getSales(text);
		} catch (Exception e) {
			sales = new ArrayList<>();
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea bilatzean: " + e.getMessage(), null));
		}
	}

	public String statusText(int code) {
		for (SaleStatus s : createSaleBean.getStatusList()) {
			if (s.getCode() == code) {
				return s.getStatus();
			}
		}
		return String.valueOf(code);
	}

	public void close() {
		selected = null;
	}

	public String getText() {
		return text;
	}

	public void setText(String text) {
		this.text = text;
	}

	public List<Sale> getSales() {
		if (sales == null) {
			search();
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
}