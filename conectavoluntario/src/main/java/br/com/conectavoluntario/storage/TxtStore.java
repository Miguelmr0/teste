package br.com.conectavoluntario.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.io.IOException;

/** Guarda registros em arquivos TXT (uma linha JSON por registro). */
@Component
public class TxtStore {
    private final ObjectMapper mapper;
    private final Path pasta = Paths.get("dados");

    public TxtStore(ObjectMapper mapper) {
        this.mapper = mapper;
        try {
            Files.createDirectories(pasta);
            for (String n : List.of("voluntarios","instituicoes","oportunidades","candidaturas","participacoes","certificados")) {
                Path f = pasta.resolve(n + ".txt");
                if (Files.notExists(f)) Files.createFile(f);
            }
        } catch (IOException e) { throw new IllegalStateException("Falha ao criar arquivos de dados.", e); }
    }

    public synchronized <T> List<T> listar(String nome, Class<T> tipo) {
        try {
            List<T> itens = new ArrayList<>();
            for (String linha : Files.readAllLines(pasta.resolve(nome + ".txt"), StandardCharsets.UTF_8))
                if (!linha.isBlank()) itens.add(mapper.readValue(linha, tipo));
            return itens;
        } catch (IOException e) { throw new IllegalStateException("Falha ao ler " + nome + ".txt", e); }
    }

    public synchronized <T> void salvar(String nome, List<T> itens) {
        try {
            List<String> linhas = new ArrayList<>();
            for (T item : itens) linhas.add(mapper.writeValueAsString(item));
            Path destino = pasta.resolve(nome + ".txt"), temp = pasta.resolve(nome + ".tmp");
            Files.write(temp, linhas, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            try { Files.move(temp, destino, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
            catch (AtomicMoveNotSupportedException e) { Files.move(temp, destino, StandardCopyOption.REPLACE_EXISTING); }
        } catch (IOException e) { throw new IllegalStateException("Falha ao salvar " + nome + ".txt", e); }
    }

    public synchronized <T> T adicionar(String nome, T item, Class<T> tipo) {
        List<T> itens = listar(nome, tipo);
        itens.add(item);
        salvar(nome, itens);
        return item;
    }

    public synchronized <T> long proximoId(String nome, Class<T> tipo, String getter) {
        long maior = 0;
        for (T item : listar(nome, tipo)) try {
            Object id = tipo.getMethod(getter).invoke(item);
            if (id instanceof Number n) maior = Math.max(maior, n.longValue());
        } catch (ReflectiveOperationException ignored) {}
        return maior + 1;
    }
}
