ALTER TABLE `uploads`
    ADD COLUMN `user_id` BIGINT NOT NULL,
ADD CONSTRAINT `fk_uploads_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`);
