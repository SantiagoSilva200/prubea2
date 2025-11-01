package com.IAH.map_micro.controller;

public class LocalityDTO {
    private String localidad;
    private int cantidadIn;
    private String nivel;
    private String color;
    private Double latitud;
    private Double longitud;

    public LocalityDTO() {}

    public LocalityDTO(String localidad, int cantidadIn, String nivel, String color, Double latitud, Double longitud) {
        this.localidad = localidad;
        this.cantidadIn = cantidadIn;
        this.nivel = nivel;
        this.color = color;
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public String getLocalidad() {
        return localidad;
    }

    public void setLocalidad(String localidad) {
        this.localidad = localidad;
    }

    public int getCantidad() {
        return cantidadIn;
    }

    public void setCantidad(int cantidad) {
        this.cantidadIn = cantidad;
    }

    public String getNivel() {
        return nivel;
    }

    public void setNivel(String nivel) {
        this.nivel = nivel;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public Double getLatitud() {
        return latitud;
    }

    public void setLatitud(Double latitud) {
        this.latitud = latitud;
    }

    public Double getLongitud() {
        return longitud;
    }
    public void setLongitud(Double longitud) {
        this.longitud = longitud;
    }
}