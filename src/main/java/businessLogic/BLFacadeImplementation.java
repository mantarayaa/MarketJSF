package businessLogic;

import java.awt.Image;
import java.awt.image.BufferedImage;
import dataAccess.HibernateDataAccess;
import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.List;

import javax.imageio.ImageIO;

import domain.Sale;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;

/**
 * Implementa la lógica de negocio como un servicio web.
 */

public class BLFacadeImplementation implements BLFacade {
	private static final int baseSize = 160;

	private static final String basePath = "src/main/resources/images/";
	HibernateDataAccess dbManager;

	public BLFacadeImplementation() {
		System.out.println("Creating BLFacadeImplementation instance");
		dbManager = new HibernateDataAccess();
	}

	public BLFacadeImplementation(HibernateDataAccess da) {
		System.out.println("Creating BLFacadeImplementation instance with DataAccess parameter");
		dbManager = da;
	}

	/**
	 * {@inheritDoc}
	 */
	public Sale createSale(String title, String description, int status, float price, Date pubDate, String sellerEmail,
			File file) throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException {
		dbManager.open();
		try {
			return dbManager.createSale(title, description, status, price, pubDate, sellerEmail, file);
		} finally {
			dbManager.close();
		}
	}

	/**
	 * {@inheritDoc}
	 */
	public List<Sale> getSales(String desc) {
		dbManager.open();
		List<Sale> rides = dbManager.getSales(desc);
		dbManager.close();
		return rides;
	}

	/**
	 * {@inheritDoc}
	 */
	public List<Sale> getPublishedSales(String desc, Date pubDate) {
		dbManager.open();
		List<Sale> rides = dbManager.getPublishedSales(desc, pubDate);
		dbManager.close();
		return rides;
	}

	/**
	 * {@inheritDoc}
	 */
	public BufferedImage getFile(String fileName) {
		return dbManager.getFile(fileName);
	}

	public void close() {
		dbManager.close();
	}

	/**
	 * {@inheritDoc}
	 */
	public void initializeBD() {
		dbManager.open();
		dbManager.initializeDB();
		dbManager.close();
	}

	/**
	 * {@inheritDoc}
	 */
	public Image downloadImage(String imageName) {
		File image = new File(basePath + imageName);
		try {
			return ImageIO.read(image);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return null;
	}

}
