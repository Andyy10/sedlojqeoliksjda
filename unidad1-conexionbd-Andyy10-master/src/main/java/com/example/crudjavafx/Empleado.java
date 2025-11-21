package com.example.crudjavafx;

public class Empleado {
    private final int id;
    private String nombre;
    private String puesto;
    private double salario;

    public Empleado(int id, String nombre, String puesto, double salario){
        this.id = id;
        this.nombre = nombre;
        System.out.println("nombre es " + nombre);
        this.puesto = puesto;
        System.out.println("puesto es " + puesto);
        this.salario = salario;
    }

    public int getId(){
        return id;
    }

    public String getNombre(){
        return nombre;
    }

    public String getPuesto(){
        return puesto;
    }

    public double getSalario(){
        return salario;
    }

    public void setNombre(String nombre){
        this.nombre = nombre;
    }

    public void setPuesto(String puesto){
        this.puesto = puesto;
    }

    public void setSalario(double salario){
        this.salario = salario;
    }

    @Override
    public String toString(){
        return "ID: " + getId() + ", Nombre: " + getNombre() + ", Puesto: " + getPuesto() + ", Salario: " + getSalario();
    }
}
