package com.chemistryacademy.lms.model;

import jakarta.persistence.*;

@Entity
@Table(name="practicals", uniqueConstraints=@UniqueConstraint(columnNames={"course_id","practicalNumber"}))
public class Practical {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="course_id")
    private Course course;
    @Column(nullable=false) private Integer practicalNumber;
    @Column(nullable=false) private String title;
    private String topic;
    @Column(length=5000) private String aim;
    @Column(length=8000) private String procedureText;
    @Column(length=5000) private String observations;
    @Column(length=3000) private String result;
    @Column(length=3000) private String precautions;
    private boolean published = false;

    public Practical() {}
    public Long getId(){return id;}
    public Course getCourse(){return course;}
    public void setCourse(Course v){course=v;}
    public Integer getPracticalNumber(){return practicalNumber;}
    public void setPracticalNumber(Integer v){practicalNumber=v;}
    public String getTitle(){return title;}
    public void setTitle(String v){title=v;}
    public String getTopic(){return topic;}
    public void setTopic(String v){topic=v;}
    public String getAim(){return aim;}
    public void setAim(String v){aim=v;}
    public String getProcedureText(){return procedureText;}
    public void setProcedureText(String v){procedureText=v;}
    public String getObservations(){return observations;}
    public void setObservations(String v){observations=v;}
    public String getResult(){return result;}
    public void setResult(String v){result=v;}
    public String getPrecautions(){return precautions;}
    public void setPrecautions(String v){precautions=v;}
    public boolean isPublished(){return published;}
    public void setPublished(boolean v){published=v;}
}
