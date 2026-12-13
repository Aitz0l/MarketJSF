package businessLogic;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.List;

import javax.imageio.ImageIO;

import dataAccess.HibernateDataAccess;
import domain.Purchase;
import domain.Sale;
import domain.Seller;
import exceptions.MustBeLaterThanTodayException;
import exceptions.OwnSaleException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;
import exceptions.SaleAlreadySoldException;

/**
 * Aldatu den gauza bakarra datuen atzipen klasea da: DataAccess (ObjectDB)
 * ordez HibernateDataAccess. HibernateDataAccess-ek transakzio bakoitza berak
 * kudeatzen du, beraz ez da beharrezkoa open()/close() deitzea.
 */
public class BLFacadeImplementation implements BLFacade {

	private static final String basePath = "src/main/resources/images/";

	HibernateDataAccess dbManager;

	public BLFacadeImplementation() {
		System.out.println("Creating BLFacadeImplementation instance");
		dbManager = new HibernateDataAccess();
	}

	public BLFacadeImplementation(HibernateDataAccess da) {
		System.out.println("Creating BLFacadeImplementation instance with HibernateDataAccess parameter");
		dbManager = da;
	}

	@Override
	public Sale createSale(String title, String description, int status, Float price, Date pubDate, String sellerEmail,
			File file) throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException {
		return dbManager.createSale(title, description, status, price, pubDate, sellerEmail, file);
	}

	@Override
	public List<Sale> getSales(String desc) {
		return dbManager.getSales(desc);
	}

	@Override
	public List<Sale> getSalesByStatus(int status) {
		return dbManager.getSalesByStatus(status);
	}

	@Override
	public List<Sale> getPublishedSales(String desc, Date pubDate) {
		return dbManager.getPublishedSales(desc, pubDate);
	}

	public BufferedImage getFile(String fileName) {
		return dbManager.getFile(fileName);
	}

	@Override
	public void initializeBD() {
		dbManager.initializeDB();
	}

	@Override
	public Image downloadImage(String imageName) {
		File image = new File(basePath + imageName);
		try {
			return ImageIO.read(image);
		} catch (IOException e) {
			e.printStackTrace();
			return null;
		}
	}

	@Override
	public boolean register(String name, String email, String password) {
		return dbManager.register(name, email, password);
	}

	@Override
	public Seller login(String name, String password) {
		return dbManager.login(name, password);
	}

	@Override
	public Purchase buySale(String buyerEmail, Integer saleNumber)
			throws ParamNullException, OwnSaleException, SaleAlreadySoldException {
		return dbManager.buySale(buyerEmail, saleNumber);
	}

	@Override
	public List<Purchase> getPurchases(String buyerEmail, String desc) {
		return dbManager.getPurchases(buyerEmail, desc);
	}
}
