package businessLogic;

import java.awt.Image;
import java.io.File;
import java.util.Date;
import java.util.List;

import domain.Purchase;
import domain.Sale;
import domain.Seller;
import exceptions.MustBeLaterThanTodayException;
import exceptions.OwnSaleException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;
import exceptions.SaleAlreadySoldException;

/**
 * Negozioaren logikaren interfazea. JAX-WS anotazioak (@WebService, @WebMethod)
 * kenduta: negozioaren logika web zerbitzarian dago, JSF beanek zuzenean
 * erabiltzen dute.
 */
public interface BLFacade {

	public Sale createSale(String title, String description, int status, float price, Date pubDate, String sellerEmail,
			File file) throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException;

	public List<Sale> getSales(String desc);

	public List<Sale> getSalesByStatus(int status);

	public List<Sale> getPublishedSales(String desc, Date pubDate);

	public void initializeBD();

	public Image downloadImage(String imageName);

	public boolean register(String name, String email, String password);

	public Seller login(String name, String password);

	public Purchase buySale(String buyerEmail, Integer saleNumber)
			throws ParamNullException, OwnSaleException, SaleAlreadySoldException;

	public List<Purchase> getPurchases(String buyerEmail, String desc);
}
