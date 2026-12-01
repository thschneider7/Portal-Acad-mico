package com.portalacademico.controller;

import com.portalacademico.dto.TurmaAtualizacaoRequest;
import com.portalacademico.dto.TurmaCriacaoRequest;
import com.portalacademico.dto.TurmaResponse;
import com.portalacademico.service.TurmaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/turmas")
public class TurmaController {

    private final TurmaService service;

    public TurmaController(TurmaService service) {
        this.service = service;
    }

    @GetMapping
    public List<TurmaResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{codigo}")
    public TurmaResponse buscar(@PathVariable String codigo) {
        return service.buscar(codigo);
    }

    @PostMapping
    public ResponseEntity<TurmaResponse> criar(@Valid @RequestBody TurmaCriacaoRequest request) {
        TurmaResponse criada = service.criar(request);
        return ResponseEntity.created(URI.create("/api/turmas/" + criada.codigo())).body(criada);
    }

    @PutMapping("/{codigo}")
    public TurmaResponse atualizar(@PathVariable String codigo,
                                   @Valid @RequestBody TurmaAtualizacaoRequest request) {
        return service.atualizar(codigo, request);
    }

    @DeleteMapping("/{codigo}")
    public ResponseEntity<Void> excluir(@PathVariable String codigo) {
        service.excluir(codigo);
        return ResponseEntity.noContent().build();
    }
}
