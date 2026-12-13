package dataAccess;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.List;

import javax.imageio.ImageIO;

import configuration.UtilDate;
import domain.Purchase;
import domain.Sale;
import domain.Seller;
import exceptions.MustBeLaterThanTodayException;
import exceptions.OwnSaleException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;
import exceptions.SaleAlreadySoldException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

/**
 * DataAccess klasearen ordezkoa: ObjectDB ordez Hibernate (JPA) erabiltzen du.
 * 
 * Eragiketa bakoitzak bere EntityManager-a sortzen du, transakzio bat egiten du
 * eta EntityManager-a ixten du (lab-hibernate 1.6 atalaren eskema). Horregatik
 * BLFacadeImplementation-ek ez du open()/close() metodoei deitu behar.
 */
public class HibernateDataAccess {

	private static final int baseSize = 160;
	private static final String basePath = "src/main/resources/images/";

	public HibernateDataAccess() {
		// Datu-basea hutsik badago (lehenengo exekuzioa), hasierako datuak sartu
		if (isEmpty()) {
			initializeDB();
		}
		System.out.println("HibernateDataAccess created");
	}

	private boolean isEmpty() {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			Long n = em.createQuery("SELECT COUNT(s) FROM Seller s", Long.class).getSingleResult();
			return n == 0;
		} finally {
			em.close();
		}
	}

	/** Datu-basea hustu eta hasierako datuak sartu. */
	public void initializeDB() {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();

			// Lehenengo Sale (FK dutenak) eta gero Seller
			em.createQuery("DELETE FROM Purchase").executeUpdate();
			em.createQuery("DELETE FROM Sale").executeUpdate();
			em.createQuery("DELETE FROM Seller").executeUpdate();

			Seller seller1 = new Seller("seller1@gmail.com", "Aitor Fernandez", "aurrera");
			Seller seller2 = new Seller("seller22@gmail.com", "Ane Gaztañaga", "aurrera");
			Seller seller3 = new Seller("seller3@gmail.com", "Test Seller", "aurrera");

			Date today = UtilDate.trim(new Date());

			seller1.addSale("futbol baloia", "oso polita, gutxi erabilita", 10, 2, today, null);
			seller1.addSale("salomon mendiko botak", "44 zenbakia, 3 ateraldi", 20, 2, today, null);
			seller1.addSale("samsung 42\" telebista", "berria, erabili gabe", 175, 1, today, null);

			seller2.addSale("imac 27", "7 urte, dena ondo dabil", 1, 200, today, null);
			seller2.addSale("iphone 17", "oso gutxi erabilita", 2, 400, today, null);
			seller2.addSale("orbea mendiko bizikleta", "29\" 10 urte, mantenua behar du", 3, 225, today, null);
			seller2.addSale("polar kilor erlojua", "Vantage M, ondo dago", 3, 30, today, null);

			seller3.addSale("sukaldeko mahaia", "1.8*0.8, 4 aulkiekin. Prezio finkoa", 3, 45, today, null);

			// cascade=PERSIST denez, saltzaileekin batera eskaintzak ere txertatzen dira
			em.persist(seller1);
			em.persist(seller2);
			em.persist(seller3);

			em.getTransaction().commit();
			System.out.println("Db initialized");
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			e.printStackTrace();
		} finally {
			em.close();
		}
	}

	public Sale createSale(String title, String description, int status, Float price, Date pubDate, String sellerEmail,
			File file) throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException {
		System.out.println(">> HibernateDataAccess: createSale=> title= " + title + " seller=" + sellerEmail);

		if (title == null || description == null || price == null || pubDate == null || sellerEmail == null) {
			throw new ParamNullException("ERROR, inongo parametrorik ezin da null izan");
		}
		if (pubDate.before(UtilDate.trim(new Date()))) {
			throw new MustBeLaterThanTodayException("ERROR, data gaur baino beranduago izan behar da");
		}

		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();

			Seller seller = em.find(Seller.class, sellerEmail);
			if (seller == null) {
				throw new ParamNullException("ERROR, inongo parametrorik ezin da null izan");
			}
			if (seller.doesSaleExists(title)) {
				throw new SaleAlreadyExistException("ERROR, Eskaintza existizen da");
			}

			Sale sale = seller.addSale(title, description, status, price, pubDate, file);
			// Seller kudeatua dago eta cascade=PERSIST: commit-ean Sale berria txertatzen
			// da
			em.getTransaction().commit();

			System.out.println("sale stored " + sale + " " + seller);
			return sale;
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw e;
		} finally {
			em.close();
		}
	}

	public List<Sale> getSales(String desc) {
		System.out.println(">> HibernateDataAccess: getSales=> desc= " + desc);
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			TypedQuery<Sale> query = em.createQuery(
					"SELECT s FROM Sale s LEFT JOIN FETCH s.purchase WHERE s.title LIKE :title", Sale.class);
			query.setParameter("title", "%" + (desc == null ? "" : desc) + "%");
			List<Sale> sales = query.getResultList();
			em.getTransaction().commit();
			return sales;
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw e;
		} finally {
			em.close();
		}
	}

	public List<Sale> getSalesByStatus(int status) {
		System.out.println(">> HibernateDataAccess: getSalesByStatus=> status= " + status);
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			TypedQuery<Sale> query = em.createQuery(
					"SELECT s FROM Sale s LEFT JOIN FETCH s.purchase WHERE s.status = :status", Sale.class);
			query.setParameter("status", status);
			List<Sale> sales = query.getResultList();
			em.getTransaction().commit();
			return sales;
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw e;
		} finally {
			em.close();
		}
	}

	public List<Sale> getPublishedSales(String desc, Date pubDate) {
		System.out.println(">> HibernateDataAccess: getPublishedSales=> desc= " + desc);
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			TypedQuery<Sale> query = em.createQuery(
					"SELECT s FROM Sale s LEFT JOIN FETCH s.purchase WHERE s.title LIKE :title AND s.pubDate <= :pubDate",
					Sale.class);
			query.setParameter("title", "%" + (desc == null ? "" : desc) + "%");
			query.setParameter("pubDate", pubDate);
			List<Sale> sales = query.getResultList();
			em.getTransaction().commit();
			return sales;
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw e;
		} finally {
			em.close();
		}
	}

	public BufferedImage getFile(String fileName) {
		File file = new File(basePath + fileName);
		BufferedImage targetImg = null;
		try {
			targetImg = rescale(ImageIO.read(file));
		} catch (IOException e) {
			// irudia ez da aurkitu
		}
		return targetImg;
	}

	public BufferedImage rescale(BufferedImage originalImage) {
		BufferedImage resizedImage = new BufferedImage(baseSize, baseSize, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = resizedImage.createGraphics();
		g.drawImage(originalImage, 0, 0, baseSize, baseSize, null);
		g.dispose();
		return resizedImage;
	}

	/**
	 * Saltzaile berri bat erregistratzen du. false itzultzen du email hori
	 * existitzen bada.
	 */
	public boolean register(String name, String email, String password) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			Long n = em
					.createQuery("SELECT COUNT(s) FROM Seller s WHERE s.email = :email OR s.name = :name", Long.class)
					.setParameter("email", email).setParameter("name", name).getSingleResult();
			if (n > 0) {
				em.getTransaction().rollback();
				return false;
			}
			em.persist(new Seller(email, name, password));
			em.getTransaction().commit();
			return true;
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw e;
		} finally {
			em.close();
		}
	}

	/** Saltzailea itzultzen du email eta pasahitza zuzenak badira; bestela null. */
	public Seller login(String name, String password) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			List<Seller> result = em.createQuery("SELECT s FROM Seller s WHERE s.name = :name", Seller.class)
					.setParameter("name", name).getResultList();
			em.getTransaction().commit();
			if (result.isEmpty() || !password.equals(result.get(0).getPassword())) {
				return null;
			}
			return result.get(0);
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw e;
		} finally {
			em.close();
		}
	}

	public Purchase buySale(String buyerEmail, Integer saleNumber)
			throws ParamNullException, OwnSaleException, SaleAlreadySoldException {
		System.out.println(">> HibernateDataAccess: buySale=> buyer=" + buyerEmail + " sale=" + saleNumber);

		if (buyerEmail == null || saleNumber == null) {
			throw new ParamNullException("ERROR, parametroak ezin dira null izan");
		}

		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();

			Seller buyer = em.find(Seller.class, buyerEmail);
			Sale sale = em.find(Sale.class, saleNumber);
			if (buyer == null || sale == null) {
				throw new ParamNullException("ERROR, eroslea edo eskaintza ez da existitzen");
			}
			if (sale.getSeller().getEmail().equals(buyerEmail)) {
				throw new OwnSaleException("ERROR, ezin duzu zure eskaintza propioa erosi");
			}
			if (sale.isSold()) {
				throw new SaleAlreadySoldException("ERROR, eskaintza hau dagoeneko saldu da");
			}

			Purchase purchase = new Purchase(buyer, sale, new Date());
			sale.setPurchase(purchase);
			em.persist(purchase);

			em.getTransaction().commit();
			System.out.println("purchase stored " + purchase);
			return purchase;
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw e;
		} finally {
			em.close();
		}
	}

	/**
	 * Erosle baten erosketak itzultzen ditu (tituluan desc duten eskaintzenak),
	 * berriena lehenengo.
	 */
	public List<Purchase> getPurchases(String buyerEmail, String desc) {
		System.out.println(">> HibernateDataAccess: getPurchases=> buyer=" + buyerEmail + " desc=" + desc);
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			TypedQuery<Purchase> query = em.createQuery(
					"SELECT p FROM Purchase p JOIN FETCH p.sale s JOIN FETCH s.seller "
							+ "WHERE p.buyer.email = :email AND s.title LIKE :title ORDER BY p.purchaseDate DESC",
					Purchase.class);
			query.setParameter("email", buyerEmail);
			query.setParameter("title", "%" + (desc == null ? "" : desc) + "%");
			List<Purchase> purchases = query.getResultList();
			em.getTransaction().commit();
			return purchases;
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw e;
		} finally {
			em.close();
		}
	}
}
