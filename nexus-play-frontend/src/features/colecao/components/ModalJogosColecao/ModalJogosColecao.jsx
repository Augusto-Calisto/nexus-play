import React, { useEffect, useState } from "react";

import { Dialog } from "primereact/dialog";
import { Button } from "primereact/button";
import { ProgressSpinner } from "primereact/progressspinner";

import ModalInfoJogo from "../../../jogos/components/ModalInfoJogo/ModalInfoJogo";

import { useAxios } from "../../../../hooks/useAxios";

import { aplicarFallbackImagem, otimizarUrlImagem } from "../../../../utils/imagemJogo";

import semImagem from "../../../../assets/sem-imagem.png";
import styles from "./ModalJogosColecao.module.css";

export default function ModalJogosColecao({ modalVisivel = false, colecao = null, onModalFechado, onError }) {
    const { get } = useAxios();

    const [jogos, setJogos] = useState([]);
    const [carregando, setCarregando] = useState(false);
    const [jogoSelecionado, setJogoSelecionado] = useState(null);
    const [modalInfoJogoVisivel, setModalInfoJogoVisivel] = useState(false);

    useEffect(() => {
        if (!modalVisivel || !colecao?.id) {
            return;
        }

        setCarregando(true);

        setJogos([]);

        get(`/colecao/${colecao.id}/jogos`)
            .then((response) => {
                if (response.status === 200) {
                    setJogos(Array.isArray(response.data) ? response.data : []);
                }
            })
            .catch((exception) => {
                const mensagemErro = exception?.data?.erro || "Não foi possível carregar os jogos da coleção.";
                onError(mensagemErro);
            })
            .finally(() => {
                setCarregando(false);
            });
    }, [modalVisivel, colecao?.id, get]);

    const fecharModal = () => {
        setJogos([]);
        setJogoSelecionado(null);
        setModalInfoJogoVisivel(false);
        onModalFechado?.();
    };

    const abrirModalInfoJogo = (jogo) => {
        setJogoSelecionado(jogo);
        setModalInfoJogoVisivel(true);
    };

    const renderHeader = () => (
        <div className={styles.modalHeader}>
            <div className={styles.headerTituloGrupo}>
                <i className={`pi pi-th-large ${styles.headerIcon}`} />

                <h3 className={styles.headerTitle} title={colecao?.nome}>
                    Jogos da coleção: {colecao?.nome || ""}
                </h3>
            </div>

            {!carregando && (
                <span className={styles.totalBadge}>
                    {jogos.length} {jogos.length === 1 ? "jogo" : "jogos"}
                </span>
            )}
        </div>
    );

    const renderFooter = () => (
        <div className={styles.footerContainer}>
            <Button
                type="button"
                label="Fechar"
                icon="pi pi-times"
                severity="secondary"
                onClick={fecharModal}
                title="Clique ou pressione ESC"
            />
        </div>
    );

    return (
        <React.Fragment>
            <ModalInfoJogo
                modalVisivel={modalInfoJogoVisivel}
                jogo={jogoSelecionado}
                onModalFechado={() => setModalInfoJogoVisivel(false)}
            />

            <Dialog
                visible={modalVisivel}
                onHide={fecharModal}
                header={renderHeader()}
                footer={renderFooter()}
                draggable={false}
                resizable={false}
                className={styles.dialogContainer}
                maskClassName={styles.dialogMask}
                breakpoints={{ "960px": "85vw", "641px": "95vw" }}
            >
                {carregando ? (
                    <div className={styles.loadingContainer}>
                        <ProgressSpinner style={{ width: "42px", height: "42px" }} strokeWidth="4" />
                        <span> Carregando jogos da coleção... </span>
                    </div>

                ) : jogos.length === 0 ? (

                    <div className={styles.emptyContainer}>
                        <i className={`pi pi-inbox ${styles.emptyIcon}`} />
                        <p> Nenhum jogo encontrado nesta coleção. </p>
                    </div>

                ) : (
                    <div className={styles.jogosGrid}>
                        {jogos.map((jogo) => (
                            <div key={jogo.id} className={styles.jogoCard} onClick={() => abrirModalInfoJogo(jogo)} title="Clique para ver detalhes do jogo">
                                <div className={styles.jogoImagemContainer}>
                                    <img
                                        src={otimizarUrlImagem(jogo.urlImagem, "card") || semImagem}
                                        alt={jogo.nome}
                                        className={styles.jogoImagem}
                                        loading="lazy"
                                        decoding="async"
                                        onError={(e) => aplicarFallbackImagem(e, jogo.urlImagem, semImagem)}
                                    />
                                </div>

                                <div className={styles.jogoInfo}>
                                    <h4 className={styles.jogoNome} title={jogo.nome}>
                                        {jogo.nome}
                                    </h4>

                                    <div className={styles.jogoMeta}>
                                        <span>ID: #{jogo.id}</span>
                                        <span className={styles.jogoRating}>★ {jogo.mediaGeral ?? 0}</span>
                                    </div>
                                </div>
                            </div>
                        ))}
                    </div>
                )}
            </Dialog>
        </React.Fragment>
    );
}
