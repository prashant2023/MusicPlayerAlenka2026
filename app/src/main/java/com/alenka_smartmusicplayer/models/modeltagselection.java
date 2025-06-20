package com.alenka_smartmusicplayer.models;

public class modeltagselection {
    private String text = "";
    private String edtext = "";
    private String tagid = "";

    private boolean isSelected = false;

    public modeltagselection(String text, String txtid) {
        this.text = text;
        this.tagid = txtid;

    }

    public String getText() {
        return text;
    }

    public String getTagid() {
        return tagid;
    }


    public String geteditText() {
        return edtext;
    }

    public void setedittext(String editTextValue) {
        this.edtext = editTextValue;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((text == null) ? 0 : text.hashCode());
        result = prime * result + ((edtext == null) ? 0 : edtext.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        modeltagselection other = (modeltagselection) obj;
        if (text == null) {
            if (other.text != null)
                return false;
        } else if (!text.equals(other.text))
            return false;
        if (edtext == null) {
            if (other.edtext != null)
                return false;
        } else if (!edtext.equals(other.edtext))
            return false;
        return true;
    }

    @Override
    public String toString() {
        return text;
    }


}

