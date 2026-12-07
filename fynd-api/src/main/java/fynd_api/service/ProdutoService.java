package fynd_api.service;

import fynd_api.dto.ProdutoRequestDTO;
import fynd_api.exception.RecursoNaoEncontradoException;
import fynd_api.model.Produto;
import fynd_api.model.StatusObjeto;
import fynd_api.repository.ProdutoRepository;
import fynd_api.repository.SolicitacaoRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProdutoService {

    private final ProdutoRepository repository;
    private final CategoriaService categoriaService;
    private final SolicitacaoRepository solicitacaoRepository;

    public ProdutoService(ProdutoRepository repository,
                          CategoriaService categoriaService,
                          SolicitacaoRepository solicitacaoRepository) {
        this.repository = repository;
        this.categoriaService = categoriaService;
        this.solicitacaoRepository = solicitacaoRepository;
    }

    public List<Produto> listar() {
        List<Produto> produtos = repository.findAll();
        produtos.forEach(this::carregarPossiveisDonos);
        return produtos;
    }

    public Produto buscarPorId(Long id) {
        Produto produto = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(id));
        carregarPossiveisDonos(produto);
        return produto;
    }

    public Produto criar(ProdutoRequestDTO dados) {
        Produto produto = new Produto();
        copiarDados(dados, produto);
        return repository.save(produto);
    }

    public Produto atualizar(Long id, ProdutoRequestDTO dados) {
        Produto produto = buscarPorId(id);
        copiarDados(dados, produto);
        return repository.save(produto);
    }

    public void excluir(Long id) {
        Produto produto = buscarPorId(id);
        repository.delete(produto);
    }

    private void copiarDados(ProdutoRequestDTO dados, Produto produto) {
        produto.setNome(dados.nome());
        produto.setDescricao(dados.descricao());
        produto.setQuantidade(dados.quantidade());
        produto.setImagemUrl(caminhoLocal(dados.imagemUrl()));
        produto.setEncontradoEm(dados.encontradoEm());
        atualizarDataEncontrado(dados, produto);
        produto.setCategoria(categoriaService.buscarOuCriar(dados.categoria()).getNome());
        produto.setStatus(dados.status());
        atualizarDataDevolucao(produto);
    }

    private void atualizarDataEncontrado(ProdutoRequestDTO dados, Produto produto) {
        if (dados.dataEncontrado() != null) {
            produto.setDataEncontrado(dados.dataEncontrado());
        } else if (produto.getDataEncontrado() == null) {
            produto.setDataEncontrado(LocalDate.now());
        }
    }

    private void atualizarDataDevolucao(Produto produto) {
        if (produto.getStatus() == StatusObjeto.DEVOLVIDO) {
            if (produto.getDataDevolucao() == null) {
                produto.setDataDevolucao(LocalDateTime.now());
            }
        } else {
            produto.setDataDevolucao(null);
        }
    }

    private void carregarPossiveisDonos(Produto produto) {
        produto.setPossiveisDonos(
                solicitacaoRepository.findByProdutoIdOrderByDataSolicitacaoDesc(produto.getId())
        );
    }

    private String caminhoLocal(String url) {
        for (String prefixo : new String[]{"/api/imagens/", "/imagens/"}) {
            int inicio = url.indexOf(prefixo);
            if (inicio >= 0) {
                return url.substring(inicio);
            }
        }
        return url;
    }
}
