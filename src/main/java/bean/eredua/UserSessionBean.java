package bean.eredua;

import java.io.Serializable;

import domain.Seller;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

@Named("userSession")
@SessionScoped
public class UserSessionBean implements Serializable {
	private static final long serialVersionUID = 1L;

	private String email;
	private String name;

	public boolean isLoggedIn() {
		return email != null;
	}

	public void login(Seller seller) {
		this.email = seller.getEmail();
		this.name = seller.getName();
	}

	public String logout() {
		FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
		return "main.xhtml?faces-redirect=true";
	}

	/** Saioa hasita ez badago, login orrira bidaltzen du. */
	public String requireLogin() {
		return isLoggedIn() ? null : "login.xhtml?faces-redirect=true";
	}

	public String getEmail() {
		return email;
	}

	public String getName() {
		return name;
	}
}