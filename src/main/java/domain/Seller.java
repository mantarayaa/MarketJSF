package domain;

import java.io.File;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

@Entity
public class Seller implements Serializable {

	private static final long serialVersionUID = 1L;
	@Id
	private String email;
	private String name;
	@OneToMany(mappedBy = "seller", fetch = FetchType.EAGER, cascade = CascadeType.PERSIST)
	private List<Sale> sales = new ArrayList<Sale>();

	public Seller() {
		super();
	}

	public Seller(String email, String name) {
		this.email = email;
		this.name = name;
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

	public String toString() {
		return email + ";" + name + sales;
	}

	public Sale addSale(String title, String description, int status, float price, Date pubDate, File file) {

		Sale sale = new Sale(title, description, status, price, pubDate, file, this);
		sales.add(sale);
		return sale;
	}

	public boolean doesSaleExists(String title) {
		for (Sale s : sales)
			if (s.getTitle().compareTo(title) == 0)
				return true;
		return false;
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
		if (email != other.email)
			return false;
		return true;
	}

	public Sale removeSale(String title, String description) {
		return null;
	}

}
