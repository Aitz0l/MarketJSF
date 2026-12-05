package bean.eredua;

import businessLogic.BLFacade;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

@Named("register")
@RequestScoped
public class RegisterBean {
	private String name;
	private String email;
	private String password;
	private String confirmPassword;

	public String register() {
		FacesContext ctx = FacesContext.getCurrentInstance();

		if (!password.equals(confirmPassword)) {
			ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Pasahitzak ez datoz bat", null));
			return null;
		}

		try {
			BLFacade facade = FacadeBean.getBusinessLogic();
			boolean ok = facade.register(name.trim(), email.trim(), password);
			if (!ok) {
				ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
						"Izen edo email hori jada erregistratuta dago", null));
				return null;
			}
			ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Erregistroa ondo egin da", null));
			return "main.xhtml";
		} catch (Exception e) {
			String msg = (e.getMessage() != null) ? e.getMessage() : e.getClass().getSimpleName();
			ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, msg, null));
			return null;
		}
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getConfirmPassword() {
		return confirmPassword;
	}

	public void setConfirmPassword(String confirmPassword) {
		this.confirmPassword = confirmPassword;
	}
}