package web.bean;

import java.util.Date;

import domain.Sale;
import exceptions.*;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("crearVenta")
@RequestScoped
public class CrearVentaBean {

	@Inject
	private FacadeBean facadeBean;

	private String titulo;
	private String descripcion;
	private int estado;
	private float precio;
	private Date fecha;
	private String emailVendedor;

	public void crear() {
		FacesContext ctx = FacesContext.getCurrentInstance();
		try {
			Sale s = facadeBean.getFacade().createSale(titulo, descripcion, estado, precio, fecha, emailVendedor, null);
			
			if (s == null) {
				ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "No existe ningun vendedor con el correo \"" + emailVendedor + "\"", null));
			}
			else{
				ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Venta creada: " + s.getTitle(), null));
			}
		} catch (ParamNullException | MustBeLaterThanTodayException | SaleAlreadyExistException e) {
			ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null));
		}
	}

	public String getTitulo() { return titulo; }
	public void setTitulo(String titulo) { this.titulo = titulo; }
	public String getDescripcion() { return descripcion; }
	public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
	public int getEstado() { return estado; }
	public void setEstado(int estado) { this.estado = estado; }
	public float getPrecio() { return precio; }
	public void setPrecio(float precio) { this.precio = precio; }
	public Date getFecha() { return fecha; }
	public void setFecha(Date fecha) { this.fecha = fecha; }
	public String getEmailVendedor() { return emailVendedor; }
	public void setEmailVendedor(String emailVendedor) { this.emailVendedor = emailVendedor; }
}