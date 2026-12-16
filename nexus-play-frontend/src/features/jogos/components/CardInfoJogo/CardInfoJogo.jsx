import React, { useRef, useState } from "react";

import ModalInfoJogo from "../ModalInfoJogo/ModalInfoJogo";
import MenuContextoColecoes from "../MenuContextoColecoes/MenuContextoColecoes";

import { aplicarFallbackImagem, otimizarUrlImagem } from "../../../../utils/imagemJogo";

import semImagem from "../../../../assets/sem-imagem.png";
import styles from "./CardInfoJogo.module.css";

export default function CardInfoJogo({ jogos }) {
    const menuRef = useRef(null);

    const [jogoSelecionado, setJogoSelecionado] = useState(null);
    const [mostrarModalInfoJogo, setMostrarModalInfoJogo] = useState(false);

    const abrirMenuContexto = (e, jogoId) => {
        e.preventDefault(); // Impede o menu de contexto padrão do navegador

        if (menuRef.current) {
            menuRef.current.show(e, jogoId);
        }
    }

    const abrirModalInfoJogo = (jogo) => {
        setJogoSelecionado(jogo);
        setMostrarModalInfoJogo(true);
    }

    if (!jogos || jogos?.length === 0) {
        return (
            <div id="container-sem-jogos">
                <p className={styles.mensagemSemJogo}>
                    Nenhum jogo encontrado
                </p>
            </div>
        )
    }

    return (
        <React.Fragment>
            <ModalInfoJogo
                key="modal-info-jogo"
                modalVisivel={mostrarModalInfoJogo}
                jogo={jogoSelecionado}
                onModalFechado={() => setMostrarModalInfoJogo(false)}
            />

            <MenuContextoColecoes
                ref={menuRef}
                onFecharMenu={() => menuRef.current.hide()}
            />

            <div className={styles.gameGrid} title="Clique para ver mais informações do jogo ou clique com botão direito do mouse para adicionar o jogo a uma coleção">
                {jogos.map((jogo) => (
                    <div onClick={() => abrirModalInfoJogo(jogo)} onContextMenu={(e) => abrirMenuContexto(e, jogo.id)} id={jogo.id} key={jogo.id} className={styles.gameCard}>
                        <div className={styles.gameImageContainer}>
                            <img
                                src={otimizarUrlImagem(jogo.urlImagem, "card") || semImagem}
                                alt={jogo.nome}
                                className={styles.gameImage}
                                loading="lazy"
                                decoding="async"
                                onError={(e) => aplicarFallbackImagem(e, jogo.urlImagem, semImagem)}
                            />
                        </div>

                        <div className={styles.gameInfo}>
                            <h3 className={styles.gameName} title={jogo.nome}>
                                {jogo.nome}
                            </h3>
                        </div>
                    </div>
                ))}
            </div>
        </React.Fragment>
    )
}