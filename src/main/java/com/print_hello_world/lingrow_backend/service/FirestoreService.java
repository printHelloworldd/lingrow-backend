package com.print_hello_world.lingrow_backend.service;

import java.util.concurrent.ExecutionException;

import org.springframework.stereotype.Service;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.SetOptions;
import com.google.cloud.firestore.WriteResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.print_hello_world.lingrow_backend.entity.firestore.User;

@Service
public class FirestoreService {
    private final Firestore firestore;

    public FirestoreService(Firestore firestore) {
        this.firestore = firestore;
    }

    public User getUser(String userId) throws InterruptedException, ExecutionException {
        DocumentReference docRef = firestore.collection("users").document(userId);
        // asynchronously retrieve the document
        ApiFuture<DocumentSnapshot> future = docRef.get();
        // ...
        // future.get() blocks on response
        DocumentSnapshot document = future.get();

        return document.toObject(User.class);
    }

    public WriteResult saveUser(User user) throws InterruptedException, ExecutionException {
        // asynchronously update doc, create the document if missing
        ApiFuture<WriteResult> writeResult = firestore.collection("users").document(user.getId()).set(user,
                SetOptions.merge());

        return writeResult.get();
    }

    public String getUIDFromToken(String token) throws FirebaseAuthException {
        FirebaseToken decodedToken = FirebaseAuth.getInstance().verifyIdToken(token, false);

        return decodedToken.getUid();
    }
}
