package org.fhu86918.imdb.service;

import org.fhu86918.imdb.dto.ActorDetail;
import org.fhu86918.imdb.dto.FilmographyItem;
import org.fhu86918.imdb.model.Actor;
import org.fhu86918.imdb.model.Movie;
import org.fhu86918.imdb.model.Role;
import org.fhu86918.imdb.repository.ActorRepository;
import org.fhu86918.imdb.repository.RoleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ActorServiceImpl implements ActorService {

    private final ActorRepository actorRepository;
    private final RoleRepository roleRepository;

    public ActorServiceImpl(ActorRepository actorRepository, RoleRepository roleRepository) {
        this.actorRepository = actorRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public ActorDetail findDetail(Integer id) {
        Optional<Actor> encontrado = actorRepository.findById(id);
        if (encontrado.isEmpty()) {
            throw new NoEncontradoException("No existe el actor " + id);
        }
        Actor actor = encontrado.get();

        List<FilmographyItem> roles = new ArrayList<>();
        for (Role r : roleRepository.findByActorIdOrderByMovieYearAsc(id)) {
            Movie m = r.getMovie();
            roles.add(new FilmographyItem(m.getId(), m.getName(), m.getYear(), r.getCharacterName()));
        }

        return new ActorDetail(actor.getId(), actor.getFirstName(), actor.getLastName(), roles);
    }
}