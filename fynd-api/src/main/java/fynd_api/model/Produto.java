package fynd_api.model;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import fynd_api.config.UploadConfig;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String descricao;

    @Column(nullable = false)
    private Integer quantidade;

    @JsonSerialize(using = UploadConfig.class)
    @Column(nullable = false, columnDefinition = "TEXT")
    private String imagemUrl;

    @Column(nullable = false)
    private String encontradoEm;

    private LocalDate dataEncontrado;

    @Column(nullable = false)
    private String categoria;

    @Column(nullable = false, updatable = false)
    private LocalDateTime dataCadastro;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private StatusObjeto status;

    private LocalDateTime dataDevolucao;

    @Transient
    private List<Solicitacao> possiveisDonos = new ArrayList<>();

    @PrePersist
    public void aoCriar() {
        this.dataCadastro = LocalDateTime.now();
    }
}
