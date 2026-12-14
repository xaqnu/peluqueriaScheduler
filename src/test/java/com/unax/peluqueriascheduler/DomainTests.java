package com.unax.peluqueriascheduler;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.unax.peluqueriascheduler.domain.Citas.Cita;
import com.unax.peluqueriascheduler.domain.Citas.CitaRequest;
import com.unax.peluqueriascheduler.domain.Citas.EstadoCita;
import com.unax.peluqueriascheduler.domain.Usuarios.Cliente;
import com.unax.peluqueriascheduler.domain.Usuarios.Peluquero;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
@SpringBootTest
@ActiveProfiles("test")
class DomainTests {
   	@Test
	void citasCanBeCreated() {
		Cita cita = new Cita(
			1,
			1,
			2,
			"Corte",
		    LocalDateTime.now(), 
			LocalDateTime.now().plusHours(1), 
			EstadoCita.PENDIENTE
		                  );
		assertThat(cita.clientId()).isEqualTo(1);
		assertThat(cita.peluqueroId()).isEqualTo(2);
		assertThat(cita.tipoServicio()).isEqualTo("Corte");
		// Aquí puedes agregar pruebas para verificar que las citas se crean correctamente
	}
	@Test
	void citaCannotHaveNonpositiveId() {
		assertThrows(IllegalArgumentException.class, () -> {
			new Cita(
				-1,
				1,
				2,
				"Corte",
			    LocalDateTime.now(), 
				LocalDateTime.now().plusHours(1), 
				EstadoCita.PENDIENTE
			);
		});
	}

	@Test
	void citaCannotHaveNullTimestampInicio() {
		assertThrows(IllegalArgumentException.class, () -> {
			new Cita(
				1,
				1,
				2,
				"Corte",
			    null, 
				LocalDateTime.now().plusHours(1), 
				EstadoCita.PENDIENTE
			);
		});	
	} 
	@Test
	void citaCannotHaveNullTimestampFin() {
		assertThrows(IllegalArgumentException.class, () -> {
			new Cita(
				1,
				1,
				2,
				"Corte",
			    LocalDateTime.now(), 
				null, 
				EstadoCita.PENDIENTE
			);
		});	
	}
	@Test
	void citaCannotHaveTimestampFinBeforeTimestampInicio() {
		assertThrows(IllegalArgumentException.class, () -> {
			new Cita(
				1,
				1,
				2,
				"Corte",
			    LocalDateTime.now(), 
				LocalDateTime.now().minusHours(1), 
				EstadoCita.PENDIENTE
			);
		});	
	}

	@Test
	void citaCannotHaveNullEstado() {
		assertThrows(IllegalArgumentException.class, () -> {
			new Cita(
				1,
				1,
				2,
				"Corte",
			    LocalDateTime.now(), 
				LocalDateTime.now().plusHours(1), 
				null
			);
		});	
	}

	@Test
	void citaCannotHaveNonPositiveClientId() {
		assertThrows(IllegalArgumentException.class, () -> {
			new Cita(
				1,
				-1,
				2,
				"Corte",
			    LocalDateTime.now(), 
				LocalDateTime.now().plusHours(1), 
				EstadoCita.PENDIENTE
			);
		});	
	}
	@Test
	void citaCannotHaveNonPositivePeluqueroId() {
		assertThrows(IllegalArgumentException.class, () -> {
			new Cita(
				1,
				1,
				-2,
				"Corte",
			    LocalDateTime.now(), 
				LocalDateTime.now().plusHours(1), 
				EstadoCita.PENDIENTE
			);
		});	
	}


	@Test
	void citaRequestCanBeCreated() {
		LocalDateTime fecha = LocalDateTime.now().plusHours(1);
		CitaRequest citaRequest = new CitaRequest(
			"Corte de pelo",
		    fecha,
			1
		);
		assertThat(citaRequest.tipoServicio()).isEqualTo("Corte de pelo");
		assertThat(citaRequest.timestampInicio()).isEqualTo(fecha.truncatedTo(java.time.temporal.ChronoUnit.MINUTES));
	}

	@Test
	void clienteCanBeCreated() {
		Cliente cliente1 = new Cliente(
			1,
			"Unax",
			"unax@example.com"
		);
		Cliente cliente2 = new Cliente(
			2,
			"Unax",
			"unax2@example.com",
			"123456789"
		);
		
		assertThat(cliente1.id()).isEqualTo(1);
		assertThat(cliente1.nombre()).isEqualTo("Unax");
		assertThat(cliente1.email()).isEqualTo("unax@example.com");
		assertThat(cliente1.telefono()).isNull();
		assertThat(cliente2.id()).isEqualTo(2);
		assertThat(cliente2.telefono()).isEqualTo("123456789");
	}
	@Test
	void peluqueroCanBeCreated() {
		Peluquero peluquero = new Peluquero(
			1,
			"Pepe",
			"pepe@example.com",
			"987654321"
		);
		Peluquero peluquero2 = new Peluquero(
			2,
			"Juan",
			"juan@example.com"
		);
		assertThat(peluquero.id()).isEqualTo(1);
		assertThat(peluquero.nombre()).isEqualTo("Pepe");
		assertThat(peluquero.email()).isEqualTo("pepe@example.com");
		assertThat(peluquero.telefono()).isEqualTo("987654321");

		assertThat(peluquero2.id()).isEqualTo(2);
		assertThat(peluquero2.nombre()).isEqualTo("Juan");
		assertThat(peluquero2.email()).isEqualTo("juan@example.com");
		assertThat(peluquero2.telefono()).isNull();
	} 
}
