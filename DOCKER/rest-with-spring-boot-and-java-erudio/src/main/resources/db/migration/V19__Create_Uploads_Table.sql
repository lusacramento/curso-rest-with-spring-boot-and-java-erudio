CREATE TABLE `uploads` (
                          `id` bigint NOT NULL AUTO_INCREMENT,
                          `name` varchar(80) NOT NULL,
                          `uri` varchar(255) NOT NULL,
                          `type` varchar(80) NOT NULL,
                          `size` bigint NOT NULL,
                          PRIMARY KEY (`id`)
);