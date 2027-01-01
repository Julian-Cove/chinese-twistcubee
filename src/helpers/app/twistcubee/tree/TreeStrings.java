package app.twistcubee.tree;

import java.util.Locale;

/** New UI copy kept in code so the patch does not depend on recompiling resources. */
final class TreeStrings {
    private TreeStrings() {
    }

    static boolean isPolish() {
        try {
            return "pl".equals(Locale.getDefault().getLanguage());
        } catch (Throwable t) {
            return false;
        }
    }

    static boolean isChinese() {
        try {
            return Locale.getDefault().getLanguage().startsWith("zh");
        } catch (Throwable t) {
            return false;
        }
    }

    static String note() {
        if (isChinese()) {
            return "每走一步都会记成树上的一个节点（就是魔方下方那条树图）。点节点可以跳回那一步；换个走法就走出一条新分支。软盘按钮把这棵树保存进存档。撤销/重做会沿树前后移动。分支数不限。";
        }
        if (isPolish()) {
            return "Każdy ruch trafia do drzewa ruchów (pasek pod kostką). Dotknij węzła, aby wrócić do tej pozycji; zagraj inny ruch, aby założyć nową gałąź. Flaga przypina punkt kontrolny w bieżącej pozycji. Cofnij/Ponów chodzi po drzewie. Bez limitu gałęzi.";
        }
        return "Every move is recorded as a node of the move tree — the strip under the cube. Tap a node to jump back to that position; play a different move to start a new branch under it. The flag pins a checkpoint at the current position. Undo/redo walks the tree. No limit on branches.";
    }

    static String deleteTitle() {
        if (isChinese()) {
            return "删除分支？";
        }
        return isPolish() ? "Usunąć gałąź?" : "Delete branch?";
    }

    static String deleteMessage() {
        if (isChinese()) {
            return "会删掉这个检查点以及从它开始的整棵子树。";
        }
        return isPolish() ? "Usuwa punkt kontrolny i wszystkie gałęzie, które z niego wyszły."
                : "This removes the checkpoint and every branch that started from it.";
    }

    static String deleteOk() {
        if (isChinese()) {
            return "删除";
        }
        return isPolish() ? "Usuń" : "Delete";
    }

    static String emptyTree() {
        if (isChinese()) {
            return "走棋树：空——先走一步";
        }
        return isPolish() ? "drzewo ruchów: pusto — zagraj ruch" : "move tree: empty — play a move";
    }

    static String savedTrees() {
        if (isChinese()) {
            return "存档";
        }
        return isPolish() ? "Zapisane drzewa" : "Saved trees";
    }

    static String savedTreesEmpty() {
        if (isChinese()) {
            return "还没有保存的树。游戏里按软盘按钮保存当前这棵树。";
        }
        return isPolish() ? "Brak zapisanych drzew. W grze naciśnij flagę, aby zapisać bieżące drzewo."
                : "No saved trees yet. In a game press the flag to save the current tree.";
    }

    static String treeSaved(int count) {
        if (isChinese()) {
            return "已保存这棵树（该尺寸 " + count + "/5）";
        }
        if (isPolish()) {
            return "Zapisano drzewo (" + count + "/5 dla tego rozmiaru)";
        }
        return "Tree saved (" + count + "/5 for this size)";
    }

    static String nothingToSave() {
        if (isChinese()) {
            return "先走一步再保存";
        }
        return isPolish() ? "Najpierw zagraj ruch" : "Play a move first";
    }

    static String savedRowTitle(int size, int moves, int nodes) {
        if (isChinese()) {
            return size + "×" + size + "×" + size + " · " + moves + " 步 · " + nodes + " 个节点";
        }
        if (isPolish()) {
            return size + "×" + size + "×" + size + " · " + moves + " ruchów · " + nodes + " węzłów";
        }
        return size + "×" + size + "×" + size + " · " + moves + " moves · " + nodes + " nodes";
    }

    static String saveTreeDesc() {
        if (isChinese()) {
            return "保存这棵树";
        }
        return isPolish() ? "Zapisz drzewo" : "Save tree";
    }

    static String savedGroupTitle(int size, int count) {
        return size + "×" + size + "×" + size + " · " + count + "/5";
    }
}
