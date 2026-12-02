package com.skillloop.catalog.repository;

import com.skillloop.catalog.domain.Listing;
import com.skillloop.catalog.domain.ListingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ListingRepository extends MongoRepository<Listing, String> {

    Page<Listing> findByOwnerId(String ownerId, Pageable pageable);

    Page<Listing> findByOwnerIdAndStatus(String ownerId, ListingStatus status, Pageable pageable);
}
