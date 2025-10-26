package umg.edu.sistema_eventos.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import umg.edu.sistema_eventos.model.Evento;
import umg.edu.sistema_eventos.service.EventoService;

import java.util.List;

@RestController
// Define la URL base para todos los endpoints de este controlador
@RequestMapping("/api/v1/eventos")
// Habilita CORS para permitir que el frontend HTML se conecte
@CrossOrigin(origins = "http://localhost:8080")
public class EventoController {

    private final EventoService eventoService;

    @Autowired
    public EventoController(EventoService eventoService) {
        this.eventoService = eventoService;
    }

    // Endpoint: POST /api/v1/eventos
    // Operación: Crear un nuevo evento
    @PostMapping
    public ResponseEntity<Evento> crearEvento(@Valid @RequestBody Evento evento) {
        Evento nuevoEvento = eventoService.guardarEvento(evento);
        // Retorna 201 Created
        return new ResponseEntity<>(nuevoEvento, HttpStatus.CREATED);
    }

    // Endpoint: GET /api/v1/eventos
    // Operación: Listar todos los eventos
    @GetMapping
    public ResponseEntity<List<Evento>> obtenerTodosLosEventos() {
        List<Evento> eventos = eventoService.obtenerTodosLosEventos();
        // Retorna 200 OK
        return ResponseEntity.ok(eventos);
    }

    // Endpoint: GET /api/v1/eventos/{id}
    // Operación: Obtener un evento por su ID
    @GetMapping("/{id}")
    public ResponseEntity<Evento> obtenerEventoPorId(@PathVariable Long id) {
        return eventoService.obtenerEventoPorId(id)
                // Si lo encuentra, retorna 200 OK con el evento.
                .map(ResponseEntity::ok)
                // Si no lo encuentra, retorna 404 Not Found.
                .orElse(ResponseEntity.notFound().build());
    }

    // Endpoint: PUT /api/v1/eventos/{id}
    // Operación: Actualizar un evento existente
    @PutMapping("/{id}")
    public ResponseEntity<Evento> actualizarEvento(@PathVariable Long id, @Valid @RequestBody Evento detallesEvento) {
        return eventoService.obtenerEventoPorId(id)
                .map(eventoExistente -> {
                    // Actualiza solo los campos que nos importan
                    eventoExistente.setNombre(detallesEvento.getNombre());
                    eventoExistente.setFechaHora(detallesEvento.getFechaHora());
                    eventoExistente.setLugar(detallesEvento.getLugar());
                    eventoExistente.setPrecioEntrada(detallesEvento.getPrecioEntrada());

                    // Guarda la versión actualizada
                    Evento eventoActualizado = eventoService.guardarEvento(eventoExistente);
                    return new ResponseEntity<>(eventoActualizado, HttpStatus.OK);
                })
                .orElse(ResponseEntity.notFound().build()); // Si no lo encuentra retorna 404
    }

    // Endpoint: DELETE /api/v1/eventos/{id}
    // Operación: Eliminar un evento
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarEvento(@PathVariable Long id) {
        // Primero verifica si el evento existe antes de intentar eliminar
        if (eventoService.obtenerEventoPorId(id).isPresent()) {
            eventoService.eliminarEvento(id);
            // Retorna 204 No Content para indicar que la eliminación fue exitosa
            return ResponseEntity.noContent().build();
        }
        // Si no existe retorna 404 Not Found
        return ResponseEntity.notFound().build();
    }
}