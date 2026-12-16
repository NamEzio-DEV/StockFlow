package view;

import javax.swing.JComboBox;

/** Phan tu cua JComboBox: hien nhan, giu id. id null = "tat ca"/"chua chon". */
public record Item(Integer id, String label) {
    @Override
    public String toString() {
        return label;
    }

    public static Integer selectedId(JComboBox<Item> combo) {
        Item i = (Item) combo.getSelectedItem();
        return i == null ? null : i.id();
    }

    public static void select(JComboBox<Item> combo, Integer id) {
        for (int k = 0; k < combo.getItemCount(); k++) {
            if (java.util.Objects.equals(combo.getItemAt(k).id(), id)) {
                combo.setSelectedIndex(k);
                return;
            }
        }
        if (combo.getItemCount() > 0) {
            combo.setSelectedIndex(0);
        }
    }
}
