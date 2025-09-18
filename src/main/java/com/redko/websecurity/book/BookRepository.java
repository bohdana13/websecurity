package com.redko.websecurity.book;

/*
@author   User
@project   websecurity
@class  BookRepository
@version  1.0.0
@since 18.09.2025 - 17.55
*/

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookRepository extends MongoRepository<Book, String> {

}
