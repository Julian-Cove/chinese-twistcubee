package app.twistcubee.tree;

import java.util.List;

/** One archived game tree (every attempt = one saved tree). */
final class SavedTree {
    int size;
    long savedAt;
    List nodes;
}
