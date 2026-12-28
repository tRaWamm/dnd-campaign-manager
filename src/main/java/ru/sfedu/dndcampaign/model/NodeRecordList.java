package ru.sfedu.dndcampaign.model;

import org.simpleframework.xml.ElementList;
import org.simpleframework.xml.Root;

import java.util.ArrayList;
import java.util.List;

@Root(name = "nodes")
public class NodeRecordList {
    @ElementList(name = "node", inline = true, required = false)
    private List<NodeRecord> records = new ArrayList<>();

    public NodeRecordList() {
    }

    public NodeRecordList(List<NodeRecord> records) {
        this.records = records != null ? records : new ArrayList<>();
    }

    public List<NodeRecord> getRecords() {
        return records;
    }

    public void setRecords(List<NodeRecord> records) {
        this.records = records;
    }
}