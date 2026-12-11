package com.ossiel.pacientes.entities;

import com.ossiel.commons.dto.pacientes.PacienteRequest;
import com.ossiel.commons.enums.EstadoRegistro;
import com.ossiel.commons.exceptions.ConflictoException;
import com.ossiel.commons.exceptions.DatoInvalidoException;
import com.ossiel.commons.utils.StringCustomUtils;
import com.ossiel.commons.utils.ValoresNumericosUtils;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "PACIENTES")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Builder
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

    @Column(name = "EDAD", nullable = false)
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
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Builder.Default
    @Column(name = "ESTADO_REGISTRO", nullable = false)
    private EstadoRegistro estadoRegistro = EstadoRegistro.ACTIVO;

    public static void validarDatos(String nombre, String apellidoPaterno, String apellidoMaterno,
                                    Short edad, Double peso, Double estatura,
                                    String email, String telefono, String direccion) {
        StringCustomUtils.validarTamanio(nombre, 1, 50,
                "El nombre es requerido y debe contener entre 1 y 50 caracteres");
        StringCustomUtils.validarTamanio(apellidoPaterno, 1, 50,
                "El apellido paterno es requerido y debe contener entre 1 y 50 caracteres");
        StringCustomUtils.validarTamanio(apellidoMaterno, 1, 50,
                "El apellido materno es requerido y debe contener entre 1 y 50 caracteres");
        StringCustomUtils.validarTamanio(email, 1, 100,
                "El email es requerido y debe contener entre 1 y 100 caracteres");
        StringCustomUtils.validarTamanio(direccion, 1, 150,
                "La dirección es requerida y debe contener entre 1 y 150 caracteres");

        if (telefono == null || !telefono.trim().matches("^[0-9]{10}$")) {
            throw new DatoInvalidoException("El teléfono es requerido y debe contener exactamente 10 dígitos numéricos");
        }

        ValoresNumericosUtils.validarRangoShort(edad, (short) 1, (short) 100,
                "La edad es requerida y debe estar entre 1 y 100 años");

        if (peso == null || peso < 0.1 || peso > 200.0) {
            throw new DatoInvalidoException("El peso es requerido y debe estar entre 0.1 y 200 kg");
        }

        if (estatura == null || estatura < 1.0 || estatura > 2.0) {
            throw new DatoInvalidoException("La estatura es requerida y debe estar entre 1.0 y 2.0 m");
        }
    }

    private static double calcularIMC(double peso, double estatura) {
        double imcCalculado = peso / Math.pow(estatura, 2);
        if (imcCalculado < 10.0 || imcCalculado > 50.0) {
            throw new DatoInvalidoException(
                    "El IMC calculado (" + imcCalculado + ") está fuera del rango permitido (10.0 - 50.0)");
        }
        return imcCalculado;
    }

    private static String generarNumExpediente(String telefono) {
        return telefono.trim().replaceAll("(.)", "$1X");
    }

    private void validarNoEliminado() {
        if (this.estadoRegistro == EstadoRegistro.ELIMINADO) {
            throw new ConflictoException("El paciente ya está eliminado");
        }
    }

    public static Paciente crear(PacienteRequest request) {
        validarDatos(
                request.nombre(), request.apellidoPaterno(), request.apellidoMaterno(),
                request.edad(), request.peso(), request.estatura(),
                request.email(), request.telefono(), request.direccion()
        );

        String telefonoLimpio = request.telefono().trim();
        double imcCalculado = calcularIMC(request.peso(), request.estatura());

        return Paciente.builder()
                .nombre(request.nombre().trim())
                .apellidoPaterno(request.apellidoPaterno().trim())
                .apellidoMaterno(request.apellidoMaterno().trim())
                .edad(request.edad())
                .peso(request.peso())
                .estatura(request.estatura())
                .imc(imcCalculado)
                .email(request.email().trim().toLowerCase())
                .telefono(telefonoLimpio)
                .numExpediente(generarNumExpediente(telefonoLimpio))
                .direccion(request.direccion().trim())
                .estadoRegistro(EstadoRegistro.ACTIVO)
                .build();
    }

    public void actualizar(PacienteRequest request) {
        validarNoEliminado();
        validarDatos(
                request.nombre(), request.apellidoPaterno(), request.apellidoMaterno(),
                request.edad(), request.peso(), request.estatura(),
                request.email(), request.telefono(), request.direccion()
        );

        String telefonoLimpio = request.telefono().trim();
        this.imc = calcularIMC(request.peso(), request.estatura());

        this.nombre = request.nombre().trim();
        this.apellidoPaterno = request.apellidoPaterno().trim();
        this.apellidoMaterno = request.apellidoMaterno().trim();
        this.edad = request.edad();
        this.peso = request.peso();
        this.estatura = request.estatura();
        this.email = request.email().trim().toLowerCase();
        this.telefono = telefonoLimpio;
        this.numExpediente = generarNumExpediente(telefonoLimpio);
        this.direccion = request.direccion().trim();
    }

    public String obtenerNombreCompleto() {
        return String.join(" ",
                this.nombre,
                this.apellidoPaterno,
                this.apellidoMaterno
        );
    }

    public void eliminar() {
        validarNoEliminado();
        this.estadoRegistro = EstadoRegistro.ELIMINADO;
    }
}