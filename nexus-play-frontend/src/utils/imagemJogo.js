const RAWG_MEDIA_PREFIX = "https://media.rawg.io/media/";

/**
 * Converte URLs da CDN da RAWG para versões otimizadas (crop/resize),
 * reduzindo drasticamente o tamanho do download mantendo fallback seguro.
 */
export function otimizarUrlImagem(url, modo = "card") {
    if (!url || typeof url !== "string") {
        return null;
    }

    if (!url.includes(RAWG_MEDIA_PREFIX) || url.includes("/media/crop/") || url.includes("/media/resize/")) {
        return url;
    }

    const segmento = modo === "banner" ? "/media/resize/1280/-/" : "/media/crop/600/400/";

    return url.replace("/media/", segmento);
}

/**
 * Fallback progressivo em caso de erro de carregamento:
 * 1) tenta a URL original caso o crop/resize falhe;
 * 2) aplica a imagem padrão local.
 */
export function aplicarFallbackImagem(event, urlOriginal, fallback) {
    const img = event.currentTarget;

    if (urlOriginal && img.dataset.tentouOriginal !== urlOriginal && img.src !== urlOriginal) {
        img.dataset.tentouOriginal = urlOriginal;
        img.src = urlOriginal;
        return;
    }

    if (img.dataset.usouFallback !== "true") {
        img.dataset.usouFallback = "true";
        img.src = fallback;
    }
}
