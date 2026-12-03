
package br.com.resolveaqui.api.service;

import br.com.resolveaqui.api.dto.OrgaoRequestDTO;
import br.com.resolveaqui.api.dto.OrgaoResponseDTO;
import br.com.resolveaqui.api.model.Orgao;
import br.com.resolveaqui.api.repository.OrgaoRepository;
import br.com.resolveaqui.api.repository.EncaminhamentoRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrgaoService {

    private final OrgaoRepository repository;
    private final EncaminhamentoRepository encaminhamentoRepository;

    public OrgaoService(
            OrgaoRepository repository,
            EncaminhamentoRepository encaminhamentoRepository) {

        this.repository = repository;
        this.encaminhamentoRepository = encaminhamentoRepository;
    }

    // CADASTRAR INSTITUIÇÃO
    @Transactional
    public OrgaoResponseDTO cadastrar(OrgaoRequestDTO dto) {

        Orgao orgao = new Orgao(
                dto.nome(),
                dto.secretaria(),
                dto.descricao()
        );

        orgao.setResponsavel(dto.responsavel());
        orgao.setTelefone(dto.telefone());
        orgao.setEmail(dto.email());
        orgao.setEndereco(dto.endereco());

        Orgao orgaoSalvo = repository.save(orgao);

        return OrgaoResponseDTO.fromEntity(orgaoSalvo);
    }

    // LISTAR INSTITUIÇÕES
    @Transactional(readOnly = true)
    public List<OrgaoResponseDTO> listarTodos() {

        return repository.findAll()
                .stream()
                .map(OrgaoResponseDTO::fromEntity)
                .toList();
    }

    // EDITAR INSTITUIÇÃO
    @Transactional
    public OrgaoResponseDTO editar(Long id, OrgaoRequestDTO dto) {

        Orgao orgao = repository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Instituição não encontrada."
                        ));

        orgao.setNome(dto.nome());
        orgao.setSecretaria(dto.secretaria());
        orgao.setDescricao(dto.descricao());
        orgao.setResponsavel(dto.responsavel());
        orgao.setTelefone(dto.telefone());
        orgao.setEmail(dto.email());
        orgao.setEndereco(dto.endereco());

        Orgao orgaoAtualizado = repository.save(orgao);

        return OrgaoResponseDTO.fromEntity(orgaoAtualizado);
    }

    // EXCLUIR INSTITUIÇÃO
    @Transactional
    public void excluir(Long id) {

        Orgao orgao = repository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Instituição não encontrada."
                        ));

        if (encaminhamentoRepository.existsByOrgao_Id(id)) {
            throw new IllegalArgumentException(
                    "Esta instituição já possui encaminhamentos registrados e não pode ser excluída."
            );
        }

        repository.delete(orgao);
    }
}
