package br.com.conectavoluntario.security;

import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** Mantém tokens de login enquanto o servidor estiver ligado. */
@Service
public class SessaoService {
    public record Sessao(String tipo, Long id, String nome, String email) {}
    private final Map<String,Sessao> sessoes = new ConcurrentHashMap<>();
    public String criar(String tipo, Long id, String nome, String email) {
        String token = UUID.randomUUID().toString();
        sessoes.put(token, new Sessao(tipo,id,nome,email)); return token;
    }
    public Sessao obter(String cabecalho) {
        if (cabecalho == null) return null;
        return sessoes.get(cabecalho.replace("Bearer ","").trim());
    }
    public void remover(String cabecalho) {
        if (cabecalho != null) sessoes.remove(cabecalho.replace("Bearer ","").trim());
    }
}
