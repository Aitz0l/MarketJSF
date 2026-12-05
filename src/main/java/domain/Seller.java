package domain;

import java.io.File;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

/*
 * Aldaketak market proiektuarekin alderatuta:
 *  - JAX-WS/JAXB anotazioak kenduta (@XmlAccessorType, @XmlID, @XmlIDREF)
 *  - javax.persistence -> jakarta.persistence
 *  - @OneToMany(mappedBy="seller"): erlazioaren jabea Sale.seller da. Hau gabe Hibernatek
 *    taula osagarri bat sortuko luke (seller_sale), lab-hibernate 3-ko 6. eta 7. ataletan azaldu bezala.
 *  - fetch LAZY (defektuzkoa): saltzailea ekartzean ez dira haren eskaintza guztiak ekartzen.
 *    doesSaleExists() EntityManager irekita dagoenean exekutatu behar da.
 *  - equals() zuzenduta (== ordez Objects.equals) eta hashCode() gehituta.
 */
@Entity
public class Seller implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	private String email;
	@Column(unique = true)
	private String name;
	private String password;

	@OneToMany(mappedBy = "seller", cascade = CascadeType.PERSIST)
	private List<Sale> sales = new ArrayList<Sale>();

	public Seller() {
	}

	public Seller(String email, String name, String password) {
		this.email = email;
		this.name = name;
		this.password = password;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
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

	public List<Sale> getSales() {
		return sales;
	}

	public void setSales(List<Sale> sales) {
		this.sales = sales;
	}

	public String toString() {
		// sales ez da inprimatzen: LAZY denez, EntityManager itxita badago errorea
		// emango luke
		return email + ";" + name;
	}

	public Sale addSale(String title, String description, int status, float price, Date pubDate, File file) {
		Sale sale = new Sale(title, description, status, price, pubDate, file, this);
		sales.add(sale);
		return sale;
	}

	public boolean doesSaleExists(String title) {
		for (Sale s : sales) {
			if (s.getTitle().compareTo(title) == 0) {
				return true;
			}
		}
		return false;
	}

	public Sale removeSale(String title, String description) {
		return null;
	}

	@Override
	public int hashCode() {
		return Objects.hash(email);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Seller other = (Seller) obj;
		return Objects.equals(email, other.email);
	}
}
