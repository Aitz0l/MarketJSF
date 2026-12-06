package domain;

import java.io.Serializable;
import java.util.Date;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;

/*
 * Erosketa bat: erosle bat (Seller) eta erositako eskaintza (Sale).
 *  - N:1 Seller-ekin (erosle batek erosketa asko egin ditzake)
 *  - 1:1 Sale-rekin, unique=true: eskaintza bat behin bakarrik eros daiteke
 *    (datu-baseak berak bermatzen du, bi erosketa aldi berean gertatu arren)
 */
@Entity
public class Purchase implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer purchaseNumber;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	private Seller buyer;

	@OneToOne(optional = false)
	@JoinColumn(unique = true)
	private Sale sale;

	private Date purchaseDate;

	public Purchase() {
	}

	public Purchase(Seller buyer, Sale sale, Date purchaseDate) {
		this.buyer = buyer;
		this.sale = sale;
		this.purchaseDate = purchaseDate;
	}

	public Integer getPurchaseNumber() {
		return purchaseNumber;
	}

	public void setPurchaseNumber(Integer purchaseNumber) {
		this.purchaseNumber = purchaseNumber;
	}

	public Seller getBuyer() {
		return buyer;
	}

	public void setBuyer(Seller buyer) {
		this.buyer = buyer;
	}

	public Sale getSale() {
		return sale;
	}

	public void setSale(Sale sale) {
		this.sale = sale;
	}

	public Date getPurchaseDate() {
		return purchaseDate;
	}

	public void setPurchaseDate(Date purchaseDate) {
		this.purchaseDate = purchaseDate;
	}

	@Override
	public String toString() {
		return "Purchase [purchaseNumber=" + purchaseNumber + ", buyer=" + buyer + ", sale=" + sale + ", purchaseDate="
				+ purchaseDate + "]";
	}

}