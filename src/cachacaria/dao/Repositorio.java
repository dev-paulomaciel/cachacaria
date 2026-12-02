package cachacaria.dao;

import cachacaria.model.Entidade;
import cachacaria.util.Config;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class Repositorio<T extends Entidade> {
    private final File arquivo;
    private List<T> itens = new ArrayList<>();
    private int proximoId = 1;

    public Repositorio(String nomeArquivo) {
        this.arquivo = new File(Config.PASTA_DADOS, nomeArquivo);
        carregar();
    }

    @SuppressWarnings("unchecked")
    private void carregar() {
        if (!arquivo.exists()) return;
        try (ObjectInputStream in = new ObjectInputStream(new BufferedInputStream(new FileInputStream(arquivo)))) {
            itens = (List<T>) in.readObject();
            proximoId = in.readInt();
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Não foi possível ler o arquivo " + arquivo.getPath()
                    + ": " + e.getMessage(), e);
        }
    }

    private void salvar() {
        File pasta = arquivo.getParentFile();
        if (pasta != null && !pasta.exists()) pasta.mkdirs();
        try (ObjectOutputStream out = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(arquivo)))) {
            out.writeObject(itens);
            out.writeInt(proximoId);
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível gravar o arquivo " + arquivo.getPath()
                    + ": " + e.getMessage(), e);
        }
    }

    public T inserir(T obj) {
        obj.setId(proximoId++);
        itens.add(obj);
        salvar();
        return obj;
    }

    public void atualizar(T obj) {
        for (int i = 0; i < itens.size(); i++) {
            if (itens.get(i).getId() == obj.getId()) {
                itens.set(i, obj);
                salvar();
                return;
            }
        }
        throw new IllegalArgumentException("Registro inexistente: id " + obj.getId());
    }

    public boolean remover(int id) {
        boolean removido = itens.removeIf(o -> o.getId() == id);
        if (removido) salvar();
        return removido;
    }

    public T buscarPorId(int id) {
        for (T o : itens) if (o.getId() == id) return o;
        return null;
    }

    public List<T> listar() {
        return new ArrayList<>(itens);
    }

    public List<T> buscar(Predicate<T> filtro) {
        List<T> r = new ArrayList<>();
        for (T o : itens) if (filtro.test(o)) r.add(o);
        return r;
    }
}
