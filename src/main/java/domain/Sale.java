package domain;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.util.Date;

import javax.imageio.ImageIO;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;

/*
 * Aldaketak market proiektuarekin alderatuta:
 *  - JAX-WS/JAXB anotazioak kenduta (@XmlAccessorType, @XmlID, @XmlJavaTypeAdapter)
 *  - javax.persistence -> jakarta.persistence
 *  - @GeneratedValue(IDENTITY): MariaDBk auto_increment erabiltzen du (lab-hibernate 1.9.1)
 *  - seller atributuari @ManyToOne gehituta (Hibernatek behar du; ObjectDBk ez)
 */
@Entity
public class Sale implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer saleNumber;
	private String title;
	private String description;
	private int status;
	private float price;
	private Date pubDate;
	private String fileName;

	@ManyToOne
	private Seller seller;

	// Alderantzizko aldea: erosketaren jabea Purchase.sale da. null bada, eskaintza
	// ez da saldu.
	@OneToOne(mappedBy = "sale")
	private Purchase purchase;

	public Sale() {
	}

	public Sale(String title, String description, int status, float price, Date pubDate, File file, Seller seller) {
		this.title = title;
		this.description = description;
		this.status = status;
		this.price = price;
		this.pubDate = pubDate;
		if (file != null) {
			this.fileName = file.getName();
			try {
				BufferedImage img1 = ImageIO.read(file);
				String path = "src/main/resources/images/";
				File outputfile = new File(path + file.getName());
				ImageIO.write(img1, "png", outputfile);
			} catch (IOException e) {
				// irudia ezin bada kopiatu, eskaintza irudirik gabe sortzen da
			}
		}
		this.seller = seller;
	}

	public Integer getSaleNumber() {
		return saleNumber;
	}

	public void setSaleNumber(Integer saleNumber) {
		this.saleNumber = saleNumber;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public int getStatus() {
		return status;
	}

	public void setStatus(int status) {
		this.status = status;
	}

	public float getPrice() {
		return price;
	}

	public void setPrice(float price) {
		this.price = price;
	}

	public Date getPublicationDate() {
		return pubDate;
	}

	public void setPublicationDate(Date publicationDate) {
		this.pubDate = publicationDate;
	}

	public Seller getSeller() {
		return seller;
	}

	public void setSeller(Seller seller) {
		this.seller = seller;
	}

	public String getFile() {
		return fileName;
	}

	public Purchase getPurchase() {
		return purchase;
	}

	public void setPurchase(Purchase purchase) {
		this.purchase = purchase;
	}

	public boolean isSold() {
		return purchase != null;
	}

	public String toString() {
		return saleNumber + ";" + title + ";" + price;
	}
}
