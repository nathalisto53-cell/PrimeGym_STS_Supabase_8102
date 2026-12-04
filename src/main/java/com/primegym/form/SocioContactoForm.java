package com.primegym.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public class SocioContactoForm {
    @Size(max = 35, message = "El teléfono no puede superar 35 caracteres.")
    private String telefono;

    @Email(message = "Ingresa un correo electrónico válido.")
    @Size(max = 150, message = "El correo no puede superar 150 caracteres.")
    private String correo;

    public String getTelefono() { return telefono; }
    public void setTelefono(String value) { this.telefono = value; }
    public String getCorreo() { return correo; }
    public void setCorreo(String value) { this.correo = value; }
}
