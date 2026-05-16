package org.example.match;

/**
 * Represents a single football match, extending {@link Event} with full match statistics.
 * Stores goals, fouls, cards and corners for both the host and guest team.
 */
public class Match extends Event {

    /** Name of the stadium where the match is played. */
    private final String stadium;

    /** Name of the host team. */
    private final String host;

    /** Name of the guest team. */
    private final String guest;

    /** Goals scored by the host team. */
    private int hostPoints;

    /** Goals scored by the guest team. */
    private int guestPoints;

    /** Fouls committed by the host team. */
    private int hostFouls;

    /** Fouls committed by the guest team. */
    private int guestFouls;

    /** Yellow cards received by the host team. */
    private int hostYellowCards;

    /** Yellow cards received by the guest team. */
    private int guestYellowCards;

    /** Red cards received by the host team. */
    private int hostRedCards;

    /** Red cards received by the guest team. */
    private int guestRedCards;

    /** Corner kicks awarded to the host team. */
    private int hostCorners;

    /** Corner kicks awarded to the guest team. */
    private int guestCorners;

    /**
     * @param name    match round/name
     * @param date    date of the match
     * @param stadium stadium name
     * @param host    host team name
     * @param guest   guest team name
     */
    public Match(String name, String date, String stadium,
                 String host, String guest) {
        super(name, date);
        this.host = host;
        this.guest = guest;
        this.stadium = stadium;
    }

    /** @return host team name */
    public String getHost() { return host; }

    /** @return guest team name */
    public String getGuest() { return guest; }

    /** @return stadium name */
    public String getStadium() { return stadium; }

    /** @return goals scored by host */
    public int getHostPoints() { return hostPoints; }

    /** @param hostPoints goals scored by host */
    public void setHostPoints(int hostPoints) { this.hostPoints = hostPoints; }

    /** @return goals scored by guest */
    public int getGuestPoints() { return guestPoints; }

    /** @param guestPoints goals scored by guest */
    public void setGuestPoints(int guestPoints) { this.guestPoints = guestPoints; }

    /** @return fouls by host */
    public int getHostFouls() { return hostFouls; }

    /** @param hostFouls fouls by host */
    public void setHostFouls(int hostFouls) { this.hostFouls = hostFouls; }

    /** @return fouls by guest */
    public int getGuestFouls() { return guestFouls; }

    /** @param guestFouls fouls by guest */
    public void setGuestFouls(int guestFouls) { this.guestFouls = guestFouls; }

    /** @return yellow cards for host */
    public int getHostYellowCards() { return hostYellowCards; }

    /** @param hostYellowCards yellow cards for host */
    public void setHostYellowCards(int hostYellowCards) { this.hostYellowCards = hostYellowCards; }

    /** @return yellow cards for guest */
    public int getGuestYellowCards() { return guestYellowCards; }

    /** @param guestYellowCards yellow cards for guest */
    public void setGuestYellowCards(int guestYellowCards) { this.guestYellowCards = guestYellowCards; }

    /** @return red cards for host */
    public int getHostRedCards() { return hostRedCards; }

    /** @param hostRedCards red cards for host */
    public void setHostRedCards(int hostRedCards) { this.hostRedCards = hostRedCards; }

    /** @return red cards for guest */
    public int getGuestRedCards() { return guestRedCards; }

    /** @param guestRedCards red cards for guest */
    public void setGuestRedCards(int guestRedCards) { this.guestRedCards = guestRedCards; }

    /** @return corners for host */
    public int getHostCorners() { return hostCorners; }

    /** @param hostCorners corners for host */
    public void setHostCorners(int hostCorners) { this.hostCorners = hostCorners; }

    /** @return corners for guest */
    public int getGuestCorners() { return guestCorners; }

    /** @param guestCorners corners for guest */
    public void setGuestCorners(int guestCorners) { this.guestCorners = guestCorners; }

    @Override
    public String toString() {
        return "Match{" +
                "name=" + getName() +
                ", date=" + getDate() +
                ", stadium=" + stadium +
                ", host='" + host + '\'' +
                ", guest='" + guest + '\'' +
                ", hostPoints=" + hostPoints +
                ", guestPoints=" + guestPoints +
                ", hostFouls=" + hostFouls +
                ", guestFouls=" + guestFouls +
                ", hostYellowCards=" + hostYellowCards +
                ", guestYellowCards=" + guestYellowCards +
                ", hostRedCards=" + hostRedCards +
                ", guestRedCards=" + guestRedCards +
                ", hostCorners=" + hostCorners +
                ", guestCorners=" + guestCorners +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Match match = (Match) o;
        if (!getName().equals(match.getName())) return false;
        if (!getDate().equals(match.getDate())) return false;
        if (!stadium.equals(match.stadium)) return false;
        if (!host.equals(match.host)) return false;
        return guest.equals(match.guest);
    }

    @Override
    public int hashCode() {
        int result = getName().hashCode();
        result = 31 * result + getDate().hashCode();
        result = 31 * result + stadium.hashCode();
        result = 31 * result + host.hashCode();
        result = 31 * result + guest.hashCode();
        return result;
    }
}