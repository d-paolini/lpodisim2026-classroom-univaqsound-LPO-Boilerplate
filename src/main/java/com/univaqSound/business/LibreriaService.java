    package com.univaqSound.business;

    import java.util.List;

    import com.univaqSound.domain.Album;
    import com.univaqSound.domain.Artista;
    import com.univaqSound.domain.ArtistaGruppo;
    import com.univaqSound.domain.Brano;
    import com.univaqSound.domain.GenereMusicale;

    public interface LibreriaService {

        void aggiungiArtista(Artista a) throws BusinessException;

        void aggiungiAlbum(Album a) throws BusinessException;

        void aggiungiBrano(Brano b) throws BusinessException;

        void eliminaArtista(Artista a) throws BusinessException;

        void eliminaAlbum(Album a) throws BusinessException;

        void eliminaBrano(Brano b) throws BusinessException;

        List<Artista> trovaTuttiArtisti() throws BusinessException;

        List<Album> trovaTuttiAlbum() throws BusinessException;

        List<Brano> trovaTuttiBrani() throws BusinessException;

        void aggiornaArtista(
                Artista artista,
                String nuovoNomeArte,
                String nuovaBiografia,
                GenereMusicale nuovoGenere
        ) throws BusinessException;

        void aggiornaAlbum(
                Album album,
                String nuovoTitolo,
                int nuovoAnnoPubblicazione,
                GenereMusicale nuovoGenere,
                String nuovaCopertina
        ) throws BusinessException;

        void aggiornaBrano(
                Brano brano,
                String nuovoTitolo,
                int nuovaDurataSecondi,
                String nuovoTesto,
                GenereMusicale nuovoGenere
        ) throws BusinessException;

        void aggiungiComponenteGruppo(
                ArtistaGruppo gruppo,
                Artista componente
        ) throws BusinessException;

        void rimuoviComponenteGruppo(
                ArtistaGruppo gruppo,
                Artista componente
        ) throws BusinessException;
    }