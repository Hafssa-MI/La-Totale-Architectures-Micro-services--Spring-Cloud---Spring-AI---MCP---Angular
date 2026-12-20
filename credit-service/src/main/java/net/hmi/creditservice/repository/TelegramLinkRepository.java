package net.hmi.creditservice.repository;

import net.hmi.creditservice.entities.TelegramLink;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TelegramLinkRepository extends JpaRepository<TelegramLink, Long> { }
