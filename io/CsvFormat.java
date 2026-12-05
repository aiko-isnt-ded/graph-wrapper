package io;

/*
Supported CSV layouts:

EDGE_LIST  -> one row per relationship. Scales to millions of relationships.
    origin,destination,weight,type
    Kim Dokja,Yoo Joonghyuk,10.0,COMPANION_OF
    Kim Dokja,Han Sooyoung,1.0,
    (when reading, weight and type are optional: missing weight -> 1.0, missing type -> no type)

ADJACENCY_MATRIX -> the classic matrix. Empty cell = no relationship.
    A cell only holds a number, so relationship TYPES are not saved in this format.
    ,A,B,C
    A,,5.0,2.0
    B,5.0,,
    C,2.0,,

Labels and isolated nodes go in a separate NODES file
(GraphCsv.writeNodes / readNodesInto):
    node,label
    Kim Dokja,Human
    Bruno,Animal
*/

public enum CsvFormat {
    EDGE_LIST,
    ADJACENCY_MATRIX
}
