package bean.eredua;

import businessLogic.BLFacade;
import businessLogic.BLFacadeImplementation;
import dataAccess.HibernateDataAccess;

public class FacadeBean {
	private static FacadeBean singleton = new FacadeBean();
	private static BLFacade facadeInterface;

	private FacadeBean() {
		try {
			facadeInterface = new BLFacadeImplementation(new HibernateDataAccess());
		} catch (Throwable e) {
			// Hibernate/MariaDB konfigurazio erroreak hemen agertzen dira (DB ez dago martxan, pasahitza...)
			System.out.println("FacadeBean: negozioaren logika sortzean errorea: " + e.getMessage());
			e.printStackTrace();
		}
	}

	public static BLFacade getBusinessLogic() {
		return facadeInterface;
	}
}
