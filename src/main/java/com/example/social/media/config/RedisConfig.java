package com.example.social.media.config;

import com.example.social.media.response.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {

    @Bean
    public ObjectMapper redisObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }

    //User cache configuration
    @Bean
    public RedisTemplate<String, UserResponse> userRedisTemplate(RedisConnectionFactory connectionFactory){
        RedisTemplate<String,UserResponse> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        //configure Object Mapper for local date time serialization
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        //pass the object mapper
        Jackson2JsonRedisSerializer<UserResponse> serializer = new Jackson2JsonRedisSerializer<>(objectMapper,UserResponse.class);

        //set serializers
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(serializer);
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(serializer);

        template.afterPropertiesSet();

        return template;

    }

    @Bean
    public RedisTemplate<String, PostResponse> postRedisTemplate(RedisConnectionFactory connectionFactory,ObjectMapper redisObjectMapper){
        RedisTemplate<String,PostResponse> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        //pass the object mapper
        Jackson2JsonRedisSerializer<PostResponse> serializer = new Jackson2JsonRedisSerializer<>(redisObjectMapper,PostResponse.class);

        //set serializers
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(serializer);
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(serializer);

        template.afterPropertiesSet();

        return template;

    }

    @Bean
    public RedisTemplate<String, LikeResponse> likeRedisTemplate(RedisConnectionFactory connectionFactory,ObjectMapper redisObjectMapper){
        RedisTemplate<String,LikeResponse> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        //pass the object mapper
        Jackson2JsonRedisSerializer<LikeResponse> serializer = new Jackson2JsonRedisSerializer<>(redisObjectMapper,LikeResponse.class);

        //set serializers
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(serializer);
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(serializer);

        template.afterPropertiesSet();
        return template;
    }

    @Bean
    public RedisTemplate<String,CommentResponse> commentRedisTemplate(RedisConnectionFactory connectionFactory,ObjectMapper redisObjectMapper){
        RedisTemplate<String,CommentResponse> template=new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        //pass the object mapper
        Jackson2JsonRedisSerializer<CommentResponse> serializer = new Jackson2JsonRedisSerializer<>(redisObjectMapper, CommentResponse.class);

        //set serializers
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(serializer);
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(serializer);

        template.afterPropertiesSet();

        return template;
    }

    @Bean
    public RedisTemplate<String, CommentLikeResponse> commentLikeRedisTemplate(RedisConnectionFactory connectionFactory,ObjectMapper redisObjectMapper){
        RedisTemplate<String,CommentLikeResponse> template =new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        //pass the object mapper
        Jackson2JsonRedisSerializer<CommentLikeResponse> serializer = new Jackson2JsonRedisSerializer<>(redisObjectMapper,CommentLikeResponse.class);

        //set serializers
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(serializer);
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(serializer);

        template.afterPropertiesSet();

        return template;
    }

    @Bean
    public RedisTemplate<String, ChatMessageResponse> chatMessageRedisTemplate(RedisConnectionFactory connectionFactory,ObjectMapper redisObjectMapper){
        RedisTemplate<String,ChatMessageResponse> template =new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        //pass the object mapper
        Jackson2JsonRedisSerializer<ChatMessageResponse> serializer = new Jackson2JsonRedisSerializer<>(redisObjectMapper,ChatMessageResponse.class);

        //set serializers
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(serializer);
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(serializer);

        template.afterPropertiesSet();

        return template;
    }

}
