package bean.eredua;

import businessLogic.BLFacade;
import domain.Seller;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("login")
@RequestScoped
public class LoginBean {
	@Inject
	private UserSessionBean userSession;

	private String name;
	private String password;

	public String login() {
		FacesContext ctx = FacesContext.getCurrentInstance();
		try {
			BLFacade facade = FacadeBean.getBusinessLogic();
			Seller seller = facade.login(name.trim(), password);
			if (seller == null) {
				ctx.addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Emaila edo pasahitza okerra da", null));
				return null;
			}
			userSession.login(seller);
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

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}
}