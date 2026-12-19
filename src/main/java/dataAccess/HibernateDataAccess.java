package dataAccess;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.ResourceBundle;

import javax.imageio.ImageIO;

import configuration.UtilDate;
import domain.Sale;
import domain.Seller;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

/**
 * Implementa el dataAccess a la BD de MariaDB utilizando Hibernate (JPA)
 */
public class HibernateDataAccess {
	private EntityManager db;
	private static final int baseSize = 160;
	private static final String basePath = "src/main/resources/images/";

	public HibernateDataAccess() {
		open();
		if (isDatabaseEmpty())
			initializeDB();
		System.out.println("HibernateDataAccess created");
		close();
	}

	public HibernateDataAccess(EntityManager db) {
		this.db = db;
	}

	private boolean isDatabaseEmpty() {
		Long n = db.createQuery("SELECT COUNT(s) FROM Seller s", Long.class).getSingleResult();
		return n == 0;
	}

	public void initializeDB() {
		db.getTransaction().begin();
		try {
			Seller seller1 = new Seller("seller1@gmail.com", "Aitor Fernandez");
			Seller seller2 = new Seller("seller22@gmail.com", "Ane Gaztañaga");
			Seller seller3 = new Seller("seller3@gmail.com", "Test Seller");

			Date today = UtilDate.trim(new Date());

			seller1.addSale("futbol baloia", "oso polita, gutxi erabilita", 10, 2, today, null);
			seller1.addSale("salomon mendiko botak", "44 zenbakia, 3 ateraldi", 20, 2, today, null);
			seller1.addSale("samsung 42\" telebista", "berria, erabili gabe", 175, 1, today, null);

			seller2.addSale("imac 27", "7 urte, dena ondo dabil", 1, 200, today, null);
			seller2.addSale("iphone 17", "oso gutxi erabilita", 2, 400, today, null);
			seller2.addSale("orbea mendiko bizikleta", "29\" 10 urte, mantenua behar du", 3, 225, today, null);
			seller2.addSale("polar kilor erlojua", "Vantage M, ondo dago", 3, 30, today, null);

			seller3.addSale("sukaldeko mahaia", "1.8*0.8, 4 aulkiekin. Prezio finkoa", 3, 45, today, null);

			db.persist(seller1);
			db.persist(seller2);
			db.persist(seller3);

			db.getTransaction().commit();
			System.out.println("Db initialized");
		} catch (Exception e) {
			if (db.getTransaction().isActive())
				db.getTransaction().rollback();
			e.printStackTrace();
		}
	}

	public Sale createSale(String title, String description, int status, float price, Date pubDate, String sellerEmail,
			File file) throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException {

		System.out.println(">> HibernateDataAccess: createSale=> title= " + title + " seller=" + sellerEmail);
		if (title == null || description == null || pubDate == null || sellerEmail == null)
			throw new ParamNullException(
					ResourceBundle.getBundle("Etiquetas").getString("DataAccess.ParamNullException"));
		try {
			if (pubDate.before(UtilDate.trim(new Date()))) {
				throw new MustBeLaterThanTodayException(
						ResourceBundle.getBundle("Etiquetas").getString("DataAccess.ErrorSaleMustBeLaterThanToday"));
			}
			db.getTransaction().begin();

			Seller seller = db.find(Seller.class, sellerEmail);
			if (seller.doesSaleExists(title)) {
				db.getTransaction().commit();
				throw new SaleAlreadyExistException(
						ResourceBundle.getBundle("Etiquetas").getString("DataAccess.SaleAlreadyExist"));
			}

			Sale sale = seller.addSale(title, description, status, price, pubDate, file);

			db.getTransaction().commit();
			System.out.println("sale stored " + sale + " " + seller);

			return sale;
		} catch (NullPointerException e) {
			db.getTransaction().commit();
			return null;
		}
	}

	public List<Sale> getSales(String desc) {
		System.out.println(">> HibernateDataAccess: getSales=> from= " + desc);
		TypedQuery<Sale> query = db.createQuery("SELECT s FROM Sale s WHERE s.title LIKE ?1", Sale.class);
		query.setParameter(1, "%" + desc + "%");
		return new ArrayList<>(query.getResultList());
	}

	public List<Sale> getPublishedSales(String desc, Date pubDate) {
		System.out.println(">> HibernateDataAccess: getPublishedSales=> from= " + desc);
		TypedQuery<Sale> query = db.createQuery("SELECT s FROM Sale s WHERE s.title LIKE ?1 AND s.pubDate <=?2",
				Sale.class);
		query.setParameter(1, "%" + desc + "%");
		query.setParameter(2, pubDate);
		return new ArrayList<>(query.getResultList());
	}

	public void open() {
		db = JPAUtil.getEntityManager();
		System.out.println("HibernateDataAccess opened");
	}

	public void close() {
		if (db != null && db.isOpen())
			db.close();
		System.out.println("HibernateDataAccess closed");
	}

	public BufferedImage getFile(String fileName) {
		File file = new File(basePath + fileName);
		BufferedImage targetImg = null;
		try {
			targetImg = rescale(ImageIO.read(file));
		} catch (IOException ex) {
			// imagen no encontrada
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
}