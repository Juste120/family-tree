package juste.family_tree.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.neo4j.repository.config.EnableNeo4jRepositories;

/**
 * @author PAKOU Komi Juste
 * @since 1/17/26
 */
@Configuration
@EnableNeo4jRepositories(basePackages = "com.example.familytree.repository")
public class Neo4jConfig {
}
