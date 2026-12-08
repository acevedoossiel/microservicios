package com.ossiel.pacientes.entities;

import com.ossiel.commons.dto.pacientes.PacienteRequest;
import com.ossiel.pacientes.enums.EstadoRegistro;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "PACIENTES")
@NoArgsConstructor @AllArgsConstructor
@Getter @Builder
public class Paciente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_PACIENTE")
    private Long id;

    @Column(name = "NOMBRE", nullable = false, length = 50)
    private String nombre;

    @Column(name = "APELLIDO_PATERNO", nullable = false, length = 50)
    private String apellidoPaterno;

    @Column(name = "APELLIDO_MATERNO", nullable = false, length = 50)
    private String apellidoMaterno;

    @Column(name= "EDAD", nullable = false)
    private Short edad;

    @Column(name = "PESO", nullable = false)
    private Double peso;

    @Column(name = "ESTATURA", nullable = false)
    private Double estatura;

    @Column(name = "IMC", nullable = false)
    private Double imc;

    @Column(name = "EMAIL", nullable = false, length = 100)
    private String email;

    @Column(name = "NUM_EXPEDIENTE", nullable = false, length = 20)
    private String numExpediente;

    @Column(name = "TELEFONO", nullable = false, length = 10)
    private String telefono;

    @Column(name = "DIRECCION", nullable = false, length = 150)
    private String direccion;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(name = "ESTADO_REGISTRO", nullable = false)
    private EstadoRegistro estadoRegistro = EstadoRegistro.ACTIVO;


    public static Paciente crear(PacienteRequest request){
        return builder()
                .nombre(request.nombre())
                .apellidoPaterno(request.apellidoPaterno())
                .apellidoMaterno(request.apellidoMaterno())
                .edad(request.edad())
                .peso(request.peso())
                .estatura(request.estatura())
                .email(request.email())
                .telefono(request.telefono())
                .direccion(request.direccion())
                .build();
    }

    public void actualizar(PacienteRequest request){
        this.nombre= request.nombre();
        this.apellidoPaterno= request.apellidoPaterno();
        this.apellidoMaterno= request.apellidoMaterno();
        this.edad=request.edad();
        this.peso= request.peso();
        this.estatura= request.estatura();
        this.email= request.email();
        this.telefono= request.telefono();
        this.direccion= request.direccion();

    }

//    public BigDecimal calcularIMC(){
//        return this.peso.divide(this.estatura.pow(2),2, RoundingMode.HALF_UP);
//    }
    public Double calcularIMC() {
        double imc = this.peso / Math.pow(this.estatura, 2);
        return BigDecimal.valueOf(imc)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    public String obtenerNombreCompleto(){
        return String.join(" ",
                this.nombre,
                this.apellidoPaterno,
                this.apellidoMaterno
        );
    }

    public void darDeBaja() {
        this.estadoRegistro = EstadoRegistro.ELIMINADO;
    }

    public String generarNumExpediente(){
        String soloNumeros =this.telefono.trim().replaceAll("\\D", "");
        return String.join("X", soloNumeros.split(""));
    }

}


