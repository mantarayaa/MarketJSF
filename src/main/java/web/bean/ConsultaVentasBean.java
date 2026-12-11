package web.bean;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import domain.Sale;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("consultaVentas")
@RequestScoped
public class ConsultaVentasBean {

	@Inject
	private FacadeBean facadeBean;

	private String titulo;
	private List<Sale> ventas = new ArrayList<>();

	public void buscar() {
		FacesContext ctx = FacesContext.getCurrentInstance();
		try {
			String texto = (titulo == null) ? "" : titulo.trim();
			ventas = facadeBean.getFacade().getPublishedSales(texto, new Date());
			if (ventas.isEmpty()) {
				ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
						"No hay ofertas para \"" + texto + "\"", null));
			}
		} catch (RuntimeException e) {
			ventas = new ArrayList<>();
			ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Error al consultar las ventas: " + e.getMessage(), null));
		}
	}

	public String getTitulo() { return titulo; }
	public void setTitulo(String titulo) { this.titulo = titulo; }
	public List<Sale> getVentas() { return ventas; }
}