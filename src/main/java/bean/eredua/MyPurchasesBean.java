package bean.eredua;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import domain.Purchase;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("myPurchases")
@ViewScoped
public class MyPurchasesBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private String text = "";
	private List<Purchase> purchases;
	private Purchase selected;

	@Inject
	private CreateSaleBean createSaleBean;
	@Inject
	private UserSessionBean userSession;

	public void search() {
		selected = null;
		purchases = new ArrayList<>();
		if (!userSession.isLoggedIn()) {
			return;
		}
		try {
			purchases = FacadeBean.getBusinessLogic().getPurchases(userSession.getEmail(), text);
		} catch (Exception e) {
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

	public List<Purchase> getPurchases() {
		if (purchases == null) {
			search();
		}
		return purchases;
	}

	public void setPurchases(List<Purchase> purchases) {
		this.purchases = purchases;
	}

	public Purchase getSelected() {
		return selected;
	}

	public void setSelected(Purchase selected) {
		this.selected = selected;
	}
}