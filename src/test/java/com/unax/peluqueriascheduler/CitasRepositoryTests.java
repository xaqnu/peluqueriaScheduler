package com.unax.peluqueriascheduler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.WeekFields;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import java.util.function.Predicate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.unax.peluqueriascheduler.dbfilters.CitasFilter;
import com.unax.peluqueriascheduler.domain.TimeInterval;
import com.unax.peluqueriascheduler.domain.Citas.Cita;
import com.unax.peluqueriascheduler.domain.Citas.CitaRequest;
import com.unax.peluqueriascheduler.domain.Citas.EstadoCita;
import com.unax.peluqueriascheduler.domain.Usuarios.Cliente;
import com.unax.peluqueriascheduler.domain.Usuarios.Peluquero;
import com.unax.peluqueriascheduler.repositories.CitasRepository;
import com.unax.peluqueriascheduler.repositories.UsuariosRepository;

@SpringBootTest
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class CitasRepositoryTests {
    	@Autowired
    private CitasRepository repository;
	@Autowired
	private UsuariosRepository usuarioRepository;
	@Test
	void contextLoads() {
	}

	@Test
	void citasCanbeCreatedInDatabase() {
		Cliente cliente = new Cliente(1, "Unax", "unax@example.com");
		Peluquero peluquero = new Peluquero(1, "Pepe", "pepe@example.com", "987654321");
		CitaRequest citaRequest = new CitaRequest("Corte", LocalDateTime.now().plusDays(1),1);
		Cita cita = repository.createCita(citaRequest, cliente, peluquero);
		assertThat(cita).isNotNull();
		assertThat(cita.clientId()).isEqualTo(cliente.id());
		assertThat(cita.peluqueroId()).isEqualTo(peluquero.id());
		assertThat(cita.timestampInicio()).isEqualTo(citaRequest.timestampInicio());
		assertThat(cita.estado()).isEqualTo(EstadoCita.PENDIENTE);	
	}

	@Test
	void citasCanbeRetrievedFromDatabase() {
		Cita cita = repository.getCitaById(1);
		assertThat(cita).isNotNull();
		assertThat(cita.id()).isEqualTo(1);
	}


	@Test
	void citasFilterCanBeCreated(){
		Map<Integer,List<TimeInterval>>rangosHorarios = new HashMap<>();
		rangosHorarios.put(1, List.of(new TimeInterval(LocalTime.of(8, 0),LocalTime.of(15, 0))));
		rangosHorarios.put(2, List.of(new TimeInterval(LocalTime.of(8, 0),LocalTime.of(15, 0))));
		rangosHorarios.put(4, List.of(new TimeInterval(LocalTime.of(8, 0),LocalTime.of(15, 0))));
		CitasFilter citasFilter =  CitasFilter.builder()
											  .semana(1)
											  .anio(2026)
											  .rangosHorarios(rangosHorarios)
											  .build();
		assertThat(citasFilter.semana()).isEqualTo(1);
		assertThat(citasFilter.anio()).isEqualTo(2026);
		assertThat(citasFilter.rangosHorarios().get(1).getFirst()).isEqualTo(new TimeInterval(LocalTime.of(8, 0),LocalTime.of(15, 0)));

	}


	@ParameterizedTest(name = "{2}")
	@MethodSource("filtrosProvider")
	void citasFilterReturnsCorrectResults(CitasFilter filtro, Predicate<List<Cita>> assertion, String descripcion) {
		List<Cita> citas = repository.getCitasByFilter(filtro);
		assertTrue(assertion.test(citas), descripcion);
	}

	private Stream<Arguments> filtrosProvider() {
		Map<Integer, List<TimeInterval>> horarioCompleto = Map.of(
			1, List.of(new TimeInterval(LocalTime.of(9, 0), LocalTime.of(18, 0))),
			2, List.of(new TimeInterval(LocalTime.of(9, 0), LocalTime.of(18, 0))),
			3, List.of(new TimeInterval(LocalTime.of(9, 0), LocalTime.of(18, 0))),
			4, List.of(new TimeInterval(LocalTime.of(9, 0), LocalTime.of(18, 0))),
			5, List.of(new TimeInterval(LocalTime.of(9, 0), LocalTime.of(18, 0)))
		);
		Cliente cliente = usuarioRepository.getUsuarioById(3).toCliente();
		Peluquero peluquero = usuarioRepository.getUsuarioById(1).toPeluquero();
		return Stream.of(
			// filtros individuales
			Arguments.of(
				CitasFilter.builder().cliente(cliente).build(),
				(Predicate<List<Cita>>) citas -> citas.stream().allMatch(c -> c.clientId() == 3),
				"clienteId=3 solo devuelve citas del cliente 3"
			),
			Arguments.of(
				CitasFilter.builder().peluquero(peluquero).build(),
				(Predicate<List<Cita>>) citas -> citas.stream().allMatch(c -> c.peluqueroId() == 1),
				"peluqueroId=1 solo devuelve citas del peluquero 1"
			),
			Arguments.of(
				CitasFilter.builder().tipoServicio("Corte").build(),
				(Predicate<List<Cita>>) citas -> citas.stream().allMatch(c -> c.tipoServicio().equals("Corte")),
				"tipoServicio=Corte solo devuelve citas de ese servicio"
			),
			Arguments.of(
				CitasFilter.builder().estado(EstadoCita.CONFIRMADA).build(),
				(Predicate<List<Cita>>) citas -> citas.stream().allMatch(c -> c.estado() == EstadoCita.CONFIRMADA),
				"estado=CONFIRMADA solo devuelve citas confirmadas"
			),
			Arguments.of(
				CitasFilter.builder().noestado(EstadoCita.CANCELADA).build(),
				(Predicate<List<Cita>>) citas -> citas.stream().noneMatch(c -> c.estado() == EstadoCita.CANCELADA),
				"noestado=CANCELADA no devuelve citas canceladas"
			),
			Arguments.of(
				CitasFilter.builder().semana(20).anio(2026).build(),
				(Predicate<List<Cita>>) citas -> citas.stream().allMatch(c ->
					c.timestampInicio().get(WeekFields.ISO.weekOfWeekBasedYear()) == 20),
				"semana=20 solo devuelve citas de esa semana"
			),
			Arguments.of(
				CitasFilter.builder().mes(5).anio(2026).build(),
				(Predicate<List<Cita>>) citas -> citas.stream().allMatch(c -> c.timestampInicio().getMonthValue() == 5),
				"mes=5 solo devuelve citas de mayo"
			),
			Arguments.of(
				CitasFilter.builder().diaSemana(2).build(),
				(Predicate<List<Cita>>) citas -> citas.stream().allMatch(c -> c.timestampInicio().getDayOfWeek().getValue() == 2),
				"diaSemana=2 solo devuelve citas de martes"
			),
			Arguments.of(
				CitasFilter.builder().desde(LocalDateTime.of(2026,5,1,0,0,0)).hasta(LocalDateTime.of(2026, 5, 14,0,0,0)).build(),
				(Predicate<List<Cita>>) citas -> citas.stream().allMatch(c ->
					!c.timestampInicio().isBefore(LocalDateTime.of(2026, 5, 1,0,0,0)) &&
					!c.timestampInicio().isAfter(LocalDateTime.of(2026, 5, 14,0,0,0))),
				"desde-hasta solo devuelve citas en ese rango de fechas"
			),
			Arguments.of(
				CitasFilter.builder().rangosHorarios(horarioCompleto).build(),
				(Predicate<List<Cita>>) citas -> citas.stream().allMatch(c ->
					!c.timestampInicio().toLocalTime().isBefore(LocalTime.of(9, 0)) &&
					!c.timestampInicio().toLocalTime().isAfter(LocalTime.of(18, 0))),
				"rangosHorarios filtra correctamente por horario"
			),
			// combinaciones
			Arguments.of(
				CitasFilter.builder().peluquero(peluquero).estado(EstadoCita.CONFIRMADA).build(),
				(Predicate<List<Cita>>) citas -> citas.stream().allMatch(c ->
					c.peluqueroId() == 1 && c.estado() == EstadoCita.CONFIRMADA),
				"peluquero=1 + estado=CONFIRMADA"
			),
			Arguments.of(
				CitasFilter.builder().semana(20).anio(2026).peluquero(peluquero).build(),
				(Predicate<List<Cita>>) citas -> citas.stream().allMatch(c ->
					c.peluqueroId() == 1 &&
					c.timestampInicio().get(WeekFields.ISO.weekOfWeekBasedYear()) == 20),
				"semana=20 + peluquero=1"
			)
		);
	}
}
