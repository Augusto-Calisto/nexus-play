import React, { forwardRef, useCallback, useImperativeHandle, useRef, useState } from "react";

import { Dialog } from "primereact/dialog";
import { MultiSelect } from "primereact/multiselect";
import { Button } from "primereact/button";
import { Toast } from "primereact/toast";

import { useAuth } from "../../../../context/AuthContext";
import { useAxios } from "../../../../hooks/useAxios";

import { aplicarFallbackImagem, otimizarUrlImagem } from "../../../../utils/imagemJogo";

import semImagem from "../../../../assets/sem-imagem.png";
import styles from "./MenuContextoColecoes.module.css";

const MenuContextoColecoes = forwardRef(({ onFecharMenu }, ref) => {
    const { get, post } = useAxios();
    const { user } = useAuth();

    const toast = useRef(null);

    const [modalVisivel, setModalVisivel] = useState(false);
    const [jogoSelecionado, setJogoSelecionado] = useState(null);
    const [colecoes, setColecoes] = useState([]);
    const [colecoesSelecionadas, setColecoesSelecionadas] = useState([]);
    const [carregandoColecoes, setCarregandoColecoes] = useState(false);
    const [salvando, setSalvando] = useState(false);


    // Função para buscar coleções que o jogo já pertence
    const buscarColecoesQueJogoEsta = useCallback((jogoId) => {
        if (!user?.idUsuario || !jogoId) return;

        get(`/colecao/buscar/jogo/${jogoId}/usuario/${user.idUsuario}`)
            .then((response) => {
                if (response.status === 200) {
                    const dadosColecoes = response.data;

                    if (Array.isArray(dadosColecoes)) {
                        const idsColecoes = dadosColecoes.map((c) => (typeof c === "object" ? c.id : c));
                        setColecoesSelecionadas(idsColecoes);
                    } else {
                        setColecoesSelecionadas([]);
                    }
                }
            })
            .catch((exception) => {
                toast.current.show({
                    severity: "error",
                    summary: "Erro",
                    detail: exception.data.erro,
                    life: 3000
                });
            });
    }, [get, user?.idUsuario]);


    // Busca detalhes do jogo pelo ID
    const buscarInformacoesJogoId = (jogoId) => {
        get(`/jogos/${jogoId}`)
            .then((response) => {
                if (response.status === 200) {
                    setJogoSelecionado(response.data);
                }
            })
            .catch((exception) => {
                toast.current.show({
                    severity: "error",
                    summary: "Erro",
                    detail: exception.data.erro,
                    life: 3000
                });
            });
    };

    // Busca todas as coleções do usuário para preencher o MultiSelect
    const buscarColecoes = useCallback(() => {
        if (!user?.idUsuario) return;

        setCarregandoColecoes(true);

        get(`/colecao/usuario/${user.idUsuario}?numero-pagina=0&quantidade-pagina=50`)
            .then((response) => {
                if (response.status === 200) {
                    const { colecoes } = response.data;
                    setColecoes(colecoes);
                }
            })
            .catch((exception) => {
                toast.current.show({
                    severity: "error",
                    summary: "Erro",
                    detail: exception.data.erro,
                    life: 3000
                });
            })
            .finally(() => {
                setCarregandoColecoes(false);
            });
    }, [get, user?.idUsuario]);


    // Fecha o modal e notifica o pai sem gerar loop
    const fecharModal = useCallback(() => {
        setModalVisivel(false);

        setJogoSelecionado(null);

        setColecoesSelecionadas([]);

        if (onFecharMenu) {
            onFecharMenu();
        }
    }, [onFecharMenu]);


    // Expõe as funções "show" e "hide" para o componente pai via ref
    useImperativeHandle(ref, () => ({
        show: (event, jogoId) => {
            if (event?.preventDefault) {
                event.preventDefault();
            }

            setColecoesSelecionadas([]);
            setModalVisivel(true);

            buscarInformacoesJogoId(jogoId);
            buscarColecoesQueJogoEsta(jogoId);

            // Atualiza as coleções caso a lista esteja vazia
            if (colecoes.length === 0) {
                buscarColecoes();
            }
        },

        hide: () => {
            // Apenas desativa o modal e limpa estado sem chamar fecharModal (evita loop infinito de chamadas)
            setModalVisivel(false);
            setJogoSelecionado(null);
            setColecoesSelecionadas([]);
        }
    }));

    // Função para salvar o ID do jogo nas coleções selecionadas
    const salvarJogoNasColecoes = async () => {
        if (!jogoSelecionado) return;

        if (colecoesSelecionadas.length === 0) {
            toast.current.show({
                severity: "warn",
                summary: "Atenção",
                detail: "Selecione ao menos uma coleção para salvar.",
                life: 3000
            });

            return;
        }

        setSalvando(true);

        const jogoColecoes = {
            listaIdColecoesGamer: colecoesSelecionadas,
            jogo: jogoSelecionado,
            idUsuario: user.idUsuario
        };

        post(`/jogos/adicionar/colecoes`, jogoColecoes)
            .then((response) => {
                if (response.status === 201) {
                    toast.current.show({
                        severity: "success",
                        summary: "Sucesso",
                        detail: "Jogo adicionado com sucesso",
                        life: 3000
                    });

                    setTimeout(() => {
                        fecharModal();
                    }, 500);
                }
            })
            .catch((exception) => {
                toast.current?.show({
                    severity: "error",
                    summary: "Erro",
                    detail: exception.data.erro,
                    life: 3000
                });
            })
            .finally(() => {
                setSalvando(false);
            });
    };

    // Cabeçalho personalizado do diálogo
    const renderHeader = () => (
        <div className={styles.modalHeader}>
            <i className={`pi pi-folder-plus ${styles.headerIcon}`} />

            <h3 className={styles.headerTitle}>
                Adicionar às Coleções
            </h3>
        </div>
    );

    return (
        <React.Fragment>
            <Toast ref={toast} />

            <Dialog
                visible={modalVisivel}
                onHide={fecharModal}
                header={renderHeader()}
                draggable={false}
                resizable={false}
                className={styles.dialogContainer}
                breakpoints={{ "960px": "75vw", "641px": "90vw" }}
            >
                {jogoSelecionado ? (
                    <div className={styles.jogoPreview}>
                        <img
                            src={otimizarUrlImagem(jogoSelecionado.urlImagem, "card") || semImagem}
                            alt={jogoSelecionado.nome}
                            className={styles.jogoImagem}
                            loading="lazy"
                            decoding="async"
                            onError={(e) => aplicarFallbackImagem(e, jogoSelecionado.urlImagem, semImagem)}
                        />

                        <div className={styles.jogoInfo}>
                            <h4 className={styles.jogoNome} title={jogoSelecionado.nome}>
                                {jogoSelecionado.nome}
                            </h4>

                            <span className={styles.jogoIdBadge}>
                                ID: #{jogoSelecionado.id}
                            </span>
                        </div>
                    </div>

                ) : (
                    <div className={styles.jogoPreview}>
                        <p> Carregando informações do jogo </p>
                    </div>
                )}

                <div className={styles.campoGrupo}>
                    <label htmlFor="select-colecoes" className={styles.label}>
                        Selecione as coleções:
                    </label>

                    <MultiSelect
                        id="select-colecoes"
                        value={Array.isArray(colecoesSelecionadas) ? colecoesSelecionadas : []}
                        options={Array.isArray(colecoes) ? colecoes : []}
                        optionLabel="nome"
                        optionValue="id"
                        onChange={(e) => setColecoesSelecionadas(e.value || [])}
                        placeholder="Escolha uma ou mais coleções..."
                        filter
                        filterPlaceholder="Buscar coleção..."
                        display="chip"
                        loading={carregandoColecoes}
                        emptyMessage="Nenhuma coleção cadastrada"
                        emptyFilterMessage="Nenhuma coleção encontrada"
                        className={styles.multiSelectCustom}
                    />

                    <div className={styles.footerBotoes}>
                        <Button
                            type="button"
                            label="Fechar"
                            icon="pi pi-times"
                            severity="secondary"
                            onClick={fecharModal}
                            disabled={salvando}
                        />

                        <Button
                            type="button"
                            label="Salvar"
                            icon="pi pi-check"
                            onClick={salvarJogoNasColecoes}
                            disabled={!jogoSelecionado || colecoesSelecionadas.length === 0}
                            loading={salvando}
                        />
                    </div>
                </div>
            </Dialog>
        </React.Fragment>
    );
});

export default MenuContextoColecoes;
