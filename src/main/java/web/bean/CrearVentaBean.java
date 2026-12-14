package web.bean;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import domain.Sale;
import exceptions.*;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("crearVentas")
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
			Sale s = facadeBean.getFacade().createSale(titulo, emailVendedor, estado, estado, fecha, descripcion, null);
			
			if (s == null) {
				ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "No existe ningun vendedor con el correo \"" + emailVendedor + "\"", null));
			}
			else{
				ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "La venta se ha creado con exito" + "\"", null));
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