package com.resumeagent.travelagent.travel.tools;

public interface TravelTool<I, O> {

    String getName();

    String getDescription();

    O execute(I input);
}
