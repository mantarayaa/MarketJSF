package web.bean;

import businessLogic.BLFacade;
import businessLogic.BLFacadeImplementation;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;

@Named("facadeBean")
@ApplicationScoped
public class FacadeBean {

	private BLFacade facade;

	@PostConstruct
	public void init() {
		System.out.println(">> FacadeBean: creando la lógica de negocio");
		facade = new BLFacadeImplementation();
	}

	public BLFacade getFacade() {
		return facade;
	}
}