package com.lcx.campus.constant;

public class DormConstants {

    private DormConstants() {
    }

    public static final String DEL_FLAG_NORMAL = "0";
    public static final String DEL_FLAG_DELETED = "2";

    public static final String STATUS_NORMAL = "0";
    public static final String STATUS_MAINTENANCE = "1";
    public static final String STATUS_DISABLED = "2";

    public static final String BED_STATUS_FREE = "0";
    public static final String BED_STATUS_OCCUPIED = "1";
    public static final String BED_STATUS_LOCKED = "2";
    public static final String BED_STATUS_MAINTENANCE = "3";

    public static final Integer BUILDING_GENDER_UNSET = 0;
    public static final Integer BUILDING_GENDER_MALE = 1;
    public static final Integer BUILDING_GENDER_FEMALE = 2;

    public static final String USER_SEX_MALE = "0";
    public static final String USER_SEX_FEMALE = "1";

    public static final String SELF_SELECT_DISABLED = "0";
    public static final String SELF_SELECT_ENABLED = "1";

    public static final Integer OPERATE_SELF_SELECT = 1;
    public static final Integer OPERATE_AUTO_ASSIGN = 2;
    public static final Integer OPERATE_ASSIGN = 3;
    public static final Integer OPERATE_BATCH_ASSIGN = 4;
    public static final Integer OPERATE_CHECKOUT = 5;
    public static final Integer OPERATE_CHANGE = 6;

    public static final String ASSIGNMENT_BATCH_NO_PREFIX = "DA";
    public static final String ASSIGNMENT_BATCH_NO_TIME_CLEAN_REGEX = "[-:T.]";
    public static final int ASSIGNMENT_BATCH_NO_RANDOM_LENGTH = 6;
    public static final String ASSIGNMENT_BATCH_STATUS_SUCCESS = "SUCCESS";
}
