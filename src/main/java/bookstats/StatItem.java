package bookstats;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

public class StatItem {
    @JacksonXmlProperty
    private String value;

    @JacksonXmlProperty
    private Integer count;

    public StatItem(String value, Integer count) {
        this.value = value;
        this.count = count;
    }
    public String getValue() { return value; }
    public Integer getCount() { return count; }
}