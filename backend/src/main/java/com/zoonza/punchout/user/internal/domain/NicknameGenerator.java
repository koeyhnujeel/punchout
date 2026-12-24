package com.zoonza.punchout.user.internal.domain;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class NicknameGenerator {
    private static final List<String> ACTIONS = List.of(
            "Dreaming", "Napping", "Snoozing", "Yawning", "Sleeping", "Lounging", "Chilling", "Relaxing",
            "Stretching", "Doodling", "Dancing", "Singing", "Humming", "Whistling", "Giggling", "Laughing",
            "Smiling", "Winking", "Waving", "Hugging", "Running", "Jumping", "Hopping", "Skipping",
            "Sprinting", "Sneaking", "Escaping", "Wandering", "Strolling", "Exploring", "Surfing", "Swimming",
            "Floating", "Flying", "Gliding", "Skating", "Cycling", "Camping", "Snacking", "Munching"
    );
    private static final List<String> ANIMALS = List.of(
            "Penguin", "Otter", "Panda", "Koala", "Sloth", "Raccoon", "Capybara", "Hedgehog",
            "Hamster", "Rabbit", "Squirrel", "Chipmunk", "Beaver", "Badger", "Fox", "Wolf",
            "Bear", "Moose", "Deer", "Alpaca", "Llama", "Giraffe", "Elephant", "Hippo",
            "Kangaroo", "Wombat", "Platypus", "Quokka", "Lemur", "Meerkat", "Walrus", "Seal",
            "Dolphin", "Whale", "Octopus", "Turtle", "Flamingo", "Owl", "Duck", "Puffin"
    );

    public static Nickname generateNickname() {
        ThreadLocalRandom random = ThreadLocalRandom.current();

        String action = ACTIONS.get(random.nextInt(ACTIONS.size()));
        String animal = ANIMALS.get(random.nextInt(ANIMALS.size()));
        int number = random.nextInt(10_000);

        return new Nickname("%s%s%04d".formatted(action, animal, number));
    }
}
